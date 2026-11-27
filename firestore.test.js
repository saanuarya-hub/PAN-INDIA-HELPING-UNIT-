const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_sandeep";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "sandeepkmrds@gmail.com",
    email_verified: true,
  });
}

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated access is denied across all PIHU collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("member_registrations").get());
  await assertFails(unauthDb.collection("vmgs").where("status", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("products").where("approvalStatus", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("orders").get());
  await assertFails(unauthDb.collection("enquiries").get());
});

test("User profile: owner creation & language update succeed; role escalation fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Asha Devi",
      email: "alice@example.com",
      role: "REGISTERED_MEMBER",
      preferredLanguage: "HI",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "EN",
      updatedAt: pastDate(1000),
    })
  );

  // Self-escalation to SUPER_ADMIN must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "SUPER_ADMIN",
      updatedAt: pastDate(500),
    })
  );

  // Creating profile with SUPER_ADMIN directly for non-admin fails
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      role: "SUPER_ADMIN",
      preferredLanguage: "EN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Email spoofing test: unverified admin email cannot act as admin", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "sandeepkmrds@gmail.com",
    email_verified: false,
  }).firestore();

  await assertFails(spoofDb.collection("member_registrations").get());
  await assertFails(spoofDb.collection("activity_logs").get());
});

test("Member registrations: PII isolation, valid Kotlin create/update, and admin approval", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const superAdminDb = adminContext().firestore();
  const ts = pastDate(10000);

  const memberPayload = {
    userId: ALICE_UID,
    memberId: "",
    fullName: "Sunita Kumari",
    guardianName: "Ramesh Mahto",
    gender: "Female",
    dob: "1992-04-12",
    mobile: "9876543210",
    email: "sunita@example.com",
    aadhaarConsent: false,
    address: "Ward 4, Near Panchayat Bhawan",
    state: "Jharkhand",
    district: "Hazaribagh",
    block: "Barhi",
    panchayat: "Barhi East",
    village: "Konra",
    pinCode: "825405",
    occupation: "SHG Artisan",
    shgName: "Maa Sarna Mahila Mandal",
    membershipCategory: "SHG Member",
    skillsInterests: "Cold-pressed oil, basketry",
    bankDetailsConsent: false,
    consentAccepted: true,
    status: "PENDING",
    approvalHistory: ["2026-11-26: Application submitted"],
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(
    aliceDb.collection("member_registrations").doc("reg_alice").set(memberPayload)
  );

  // Extra @DocumentId 'id' key must fail
  await assertFails(
    aliceDb.collection("member_registrations").doc("reg_alice_2").set({
      ...memberPayload,
      id: "reg_alice_2",
    })
  );

  // Alice can query her own registrations with whereEqualTo("userId", uid)
  await assertSucceeds(
    aliceDb.collection("member_registrations").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered list or Bob reading Alice's PII must fail
  await assertFails(aliceDb.collection("member_registrations").get());
  await assertFails(bobDb.collection("member_registrations").doc("reg_alice").get());

  // Alice cannot self-approve
  await assertFails(
    aliceDb.collection("member_registrations").doc("reg_alice").update({
      status: "APPROVED",
      memberId: "PIHU-HZB-0001",
      updatedAt: pastDate(1000),
    })
  );

  // Super Admin can approve and assign unique Member ID
  await assertSucceeds(
    superAdminDb.collection("member_registrations").doc("reg_alice").update({
      status: "APPROVED",
      memberId: "PIHU-HZB-2026-0001",
      approvalNote: "Verified by Hazaribagh coordinator",
      approvedBy: "sandeepkmrds@gmail.com",
      approvalHistory: [
        "2026-11-26: Application submitted",
        "2026-11-26: Approved (PIHU-HZB-2026-0001)",
      ],
      updatedAt: pastDate(500),
    })
  );
});

test("VMGs & Meetings: creation, scoped list queries, and admin approval", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const superAdminDb = adminContext().firestore();
  const ts = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("vmgs").doc("vmg_1").set({
      vmgCode: "",
      groupName: "Sarna Mata Gram Matri Samuh",
      formationDate: "2026-11-20",
      state: "Jharkhand",
      district: "Hazaribagh",
      block: "Katkamsandi",
      panchayat: "Pelawal",
      village: "Pelawal",
      objectives: "Women SHG coordination & Sohrai craft livelihoods",
      activities: "Weekly savings & craft training",
      presidentName: "Parvati Devi",
      secretaryName: "Kiran Kumari",
      treasurerName: "Meena Devi",
      productionCoordinator: "Geeta Devi",
      marketingCoordinator: "Ritu Kumari",
      logisticsCoordinator: "Suman Devi",
      memberCount: 12,
      memberSummary: ["Parvati Devi", "Kiran Kumari"],
      createdByUid: ALICE_UID,
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot list pending VMGs he didn't create
  await assertFails(bobDb.collection("vmgs").where("createdByUid", "==", ALICE_UID).get());

  // Alice can list her own VMGs
  await assertSucceeds(aliceDb.collection("vmgs").where("createdByUid", "==", ALICE_UID).get());

  // Admin approves VMG
  await assertSucceeds(
    superAdminDb.collection("vmgs").doc("vmg_1").update({
      status: "APPROVED",
      vmgCode: "VMG-HZB-001",
      updatedAt: pastDate(1000),
    })
  );

  // Bob can now list APPROVED VMGs
  await assertSucceeds(bobDb.collection("vmgs").where("status", "==", "APPROVED").get());

  // Alice logs a meeting
  await assertSucceeds(
    aliceDb.collection("vmgs").doc("vmg_1").collection("meetings").doc("meet_1").set({
      vmgId: "vmg_1",
      createdByUid: ALICE_UID,
      meetingDate: "2026-11-25",
      agenda: "Quarterly planning",
      attendeeCount: 11,
      attendeesNote: "11 of 12 members present",
      minutes: "Reviewed mustard oil packaging plan.",
      resolutions: "Resolved to submit FSSAI documentation before pilot sales.",
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
});

test("Marketplace Products: FSSAI compliance enforcement and scoped visibility", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const superAdminDb = adminContext().firestore();
  const ts = pastDate(10000);

  // Seller submits food product without FSSAI compliance yet (PENDING)
  await assertSucceeds(
    aliceDb.collection("products").doc("prod_oil").set({
      sellerUid: ALICE_UID,
      sellerName: "Maa Sarna SHG",
      shgName: "Maa Sarna SHG",
      name: "Barhi Kacchi Ghani Mustard Oil",
      description: "Cold-pressed village mustard oil",
      category: "Mustard Oil and Edible Oils",
      village: "Konra",
      district: "Hazaribagh",
      priceInr: 240,
      unit: "1 Litre",
      stock: 25,
      specifications: "Glass bottle, cold-pressed",
      licenceInfo: "FSSAI Pending Verification",
      fssaiCompliant: false,
      requiresFssai: true,
      approvalStatus: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Approving a food product WITHOUT fssaiCompliant == true must FAIL
  await assertFails(
    superAdminDb.collection("products").doc("prod_oil").update({
      approvalStatus: "APPROVED",
      updatedAt: pastDate(1000),
    })
  );

  // Approving WITH fssaiCompliant == true succeeds
  await assertSucceeds(
    superAdminDb.collection("products").doc("prod_oil").update({
      approvalStatus: "APPROVED",
      fssaiCompliant: true,
      licenceInfo: "FSSAI Reg Verified",
      updatedAt: pastDate(500),
    })
  );
});

test("Orders, Enquiries, and Immutable Activity Logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const superAdminDb = adminContext().firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").set({
      buyerUid: ALICE_UID,
      buyerName: "Sunita Kumari",
      buyerPhone: "9876543210",
      deliveryVillageAddress: "Konra, Barhi, Hazaribagh",
      itemsSummary: ["Mustard Oil x 2"],
      totalAmountInr: 480,
      itemCount: 2,
      status: "REQUESTED",
      paymentMode: "ENQUIRY_ONLY",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(bobDb.collection("orders").doc("ord_1").get());

  await assertSucceeds(
    aliceDb.collection("enquiries").doc("enq_1").set({
      userId: ALICE_UID,
      senderName: "Sunita Kumari",
      senderPhone: "9876543210",
      enquiryType: "CSR_PARTNERSHIP",
      subject: "School Craft Workshop",
      message: "Interested in collaborating on Hazaribagh village training.",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    superAdminDb.collection("activity_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: "sandeepkmrds@gmail.com",
      actorRole: "SUPER_ADMIN",
      action: "APPROVE_MEMBER",
      targetType: "member_registrations",
      targetId: "reg_alice",
      summary: "Approved member PIHU-HZB-2026-0001",
      createdAt: ts,
    })
  );

  // Activity logs are immutable
  await assertFails(
    superAdminDb.collection("activity_logs").doc("log_1").update({
      summary: "Tampered",
    })
  );
});
