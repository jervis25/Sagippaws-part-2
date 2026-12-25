export enum AppLanguage {
  EN = 'EN',
  FIL = 'FIL',
}

export interface LocalizedStrings {
  tabAdopt: string;
  tabRescue: string;
  tabBayanihan: string;
  tabSafety: string;
  tabDesk: string;
  tabDispatch: string;
  tabAnimals: string;
  tabPipeline: string;
  tabAnalytics: string;
  heroHeadline: string;
  reportStray: string;
  aboutTitle: string;
  creatorLabel: string;
  privacyNotice: string;
  lostAndFound: string;
  donationHub: string;
  eduHub: string;
  rescueMap: string;
  medicalPassport: string;
  kycTitle: string;
  chatTitle: string;
  adoptableLabel: string;
  activeRescuesLabel: string;
  pantriesLabel: string;
  switchLanguage: string;
  dispatchList: string;
  liveRescueDispatch: string;
  liveRescueSubtitle: string;
  filterAll: string;
  filterCritical: string;
  filterUrgent: string;
  filterModerate: string;
  acceptRescueDispatch: string;
  safeAtShelter: string;
  shareAlert: string;
  reportStrayTitle: string;
  pinLocationButton: string;
  locatingGps: string;
  noActiveStraysTitle: string;
  noActiveStraysSubtitle: string;
  rescueUnavailableTitle: string;
  exitButton: string;
  statReports: string;
  statAdoptions: string;
  statShifts: string;
  statPledges: string;
  liveChatButton: string;
  workspacePersonaTitle: string;
  workspacePersonaSubtitle: string;
  activeBadge: string;
  personaAdopterLabel: string;
  personaAdopterSubtitle: string;
  personaRescuerLabel: string;
  personaRescuerSubtitle: string;
  personaShelterLabel: string;
  personaShelterSubtitle: string;
  publishPetButton: string;
  incomingRequestsTitle: string;
  incomingRequestsSubtitle: string;
  privateContactTitle: string;
  privateContactSubtitle: string;
  savePrivateProfile: string;
  moderationReportsTitle: string;
  moderationReportsSubtitle: string;
  inReviewBadge: string;
  lockedRoleBadge: string;
  requestVerificationButton: string;
  verificationPendingBadge: string;
  roleLockedNotice: string;
  adminConsoleTitle: string;
  adminConsoleSubtitle: string;
  openAdminButton: string;
}

const EN_STRINGS: LocalizedStrings = {
  tabAdopt: 'Adopt',
  tabRescue: 'Rescue',
  tabBayanihan: 'Bayanihan',
  tabSafety: 'Safety',
  tabDesk: 'Desk',
  tabDispatch: 'Dispatch',
  tabAnimals: 'Animals',
  tabPipeline: 'Pipeline',
  tabAnalytics: 'Analytics',
  heroHeadline: 'Give an Aspin or Puspin a safe home.',
  reportStray: 'Report Stray',
  aboutTitle: 'About',
  creatorLabel: 'Creator & Developer',
  privacyNotice:
    'RA 10173 Privacy Active: Public stray pins blur exact reporter coordinates to barangay grid (~1 km).',
  lostAndFound: 'Lost & Found',
  donationHub: 'Donation Hub',
  eduHub: 'Educational Hub',
  rescueMap: 'Vet & Rescue Map',
  medicalPassport: 'Medical Passport',
  kycTitle: 'Verified Badge (KYC)',
  chatTitle: 'Live Messages',
  adoptableLabel: 'Adoptable',
  activeRescuesLabel: 'Active Rescues',
  pantriesLabel: 'Pantries',
  switchLanguage: 'EN / FIL',
  dispatchList: 'Dispatch List',
  liveRescueDispatch: 'Live Rescue Dispatch',
  liveRescueSubtitle: 'Real-time stray alerts synced instantly across field rescuers',
  filterAll: 'All',
  filterCritical: 'Critical',
  filterUrgent: 'Urgent',
  filterModerate: 'Moderate',
  acceptRescueDispatch: 'Accept Rescue Dispatch',
  safeAtShelter: 'Safe at shelter',
  shareAlert: 'Share',
  reportStrayTitle: 'Report a Stray Animal',
  pinLocationButton: 'Pin My Location',
  locatingGps: 'Getting approximate GPS…',
  noActiveStraysTitle: 'No active stray alerts',
  noActiveStraysSubtitle: 'Tap Report Stray to alert nearby barangay volunteers and rescuers.',
  rescueUnavailableTitle: 'Rescue board unavailable',
  exitButton: 'Exit',
  statReports: 'Reports',
  statAdoptions: 'Adoptions',
  statShifts: 'Shifts',
  statPledges: 'Pledges',
  liveChatButton: 'Live Chat',
  workspacePersonaTitle: 'Workspace Persona',
  workspacePersonaSubtitle: 'Tailor your view as an Adopter, Field Rescuer, or Shelter Staff',
  activeBadge: 'Active',
  personaAdopterLabel: 'Adopter',
  personaAdopterSubtitle: 'Browse Aspins & Puspins and track applications',
  personaRescuerLabel: 'Field Rescuer',
  personaRescuerSubtitle: 'Claim live stray alerts and log field rescues',
  personaShelterLabel: 'Shelter Staff',
  personaShelterSubtitle: 'Manage animal intake, statuses, and pantries',
  publishPetButton: 'Publish Adoptable Aspin / Puspin',
  incomingRequestsTitle: 'Incoming Adoption Requests',
  incomingRequestsSubtitle: 'Review live applications submitted for your shelter listings',
  privateContactTitle: 'Private Contact & Home Barangay',
  privateContactSubtitle:
    'Visible strictly to your account under RA 10173. Never shown publicly on stray alerts.',
  savePrivateProfile: 'Save Private Profile',
  moderationReportsTitle: 'Your Moderation Reports',
  moderationReportsSubtitle: 'Private queue status for safety flags you submitted',
  inReviewBadge: 'In Review',
  lockedRoleBadge: 'Verified Only',
  requestVerificationButton: 'Apply for Verification (KYC)',
  verificationPendingBadge: 'KYC Pending',
  roleLockedNotice:
    'Adopters cannot switch directly to Field Rescuer or Shelter Staff. Submit KYC verification for admin approval.',
  adminConsoleTitle: 'Super Admin Console',
  adminConsoleSubtitle: 'Approve verified rescuers, shelter staff, and moderation flags',
  openAdminButton: 'Open Admin Panel',
};

const FIL_STRINGS: LocalizedStrings = {
  tabAdopt: 'Ampon',
  tabRescue: 'Sagip',
  tabBayanihan: 'Bayanihan',
  tabSafety: 'Gabay',
  tabDesk: 'Profile',
  tabDispatch: 'Dispatch',
  tabAnimals: 'Mga Hayop',
  tabPipeline: 'Aplikante',
  tabAnalytics: 'Datos',
  heroHeadline: 'Bigyan ng ligtas na tahanan ang Aspin o Puspin.',
  reportStray: 'I-report',
  aboutTitle: 'Tungkol',
  creatorLabel: 'May-akda at Developer',
  privacyNotice:
    'RA 10173 Aktibo: Nakablur ang eksaktong lokasyon ng reporter sa barangay grid (~1 km).',
  lostAndFound: 'Nawawala / Nakita',
  donationHub: 'Donasyon',
  eduHub: 'Kaalaman',
  rescueMap: 'Mapa ng Vet',
  medicalPassport: 'Pasaporte Medikal',
  kycTitle: 'Beripikasyon (KYC)',
  chatTitle: 'Live Chat',
  adoptableLabel: 'Maaaring Ampunin',
  activeRescuesLabel: 'Aktibong Sagip',
  pantriesLabel: 'Pantry',
  switchLanguage: 'FIL / EN',
  dispatchList: 'Listahan',
  liveRescueDispatch: 'Aktibong Rescue Dispatch',
  liveRescueSubtitle: 'Real-time na alerto para sa mga volunteer at field rescuer',
  filterAll: 'Lahat',
  filterCritical: 'Kritikal',
  filterUrgent: 'Apurahan',
  filterModerate: 'Katamtaman',
  acceptRescueDispatch: 'Tanggapin ang Rescue',
  safeAtShelter: 'Ligtas sa shelter',
  shareAlert: 'Ibahagi',
  reportStrayTitle: 'Mag-report ng Ligaw na Hayop',
  pinLocationButton: 'Kunin ang Lokasyon',
  locatingGps: 'Kinukuha ang tinatayang GPS…',
  noActiveStraysTitle: 'Walang aktibong alerto',
  noActiveStraysSubtitle: 'Pindutin ang I-report para abisuhan ang mga volunteer sa barangay.',
  rescueUnavailableTitle: 'Hindi mabuksan ang rescue board',
  exitButton: 'Labas',
  statReports: 'Ulat',
  statAdoptions: 'Ampon',
  statShifts: 'Shift',
  statPledges: 'Tulong',
  liveChatButton: 'Live Chat',
  workspacePersonaTitle: 'Workspace Persona',
  workspacePersonaSubtitle: 'Piliin ang mode: Adopter, Field Rescuer, o Staff ng Shelter',
  activeBadge: 'Aktibo',
  personaAdopterLabel: 'Adopter',
  personaAdopterSubtitle: 'Maghanap ng Aspin o Puspin at i-track ang aplikasyon',
  personaRescuerLabel: 'Field Rescuer',
  personaRescuerSubtitle: 'Tanggapin ang mga alerto at itala ang rescue',
  personaShelterLabel: 'Staff ng Shelter',
  personaShelterSubtitle: 'Pamahalaan ang mga hayop, status, at pantry',
  publishPetButton: 'Magdagdag ng Aspin / Puspin',
  incomingRequestsTitle: 'Mga Aplikasyon sa Pag-ampon',
  incomingRequestsSubtitle: 'Suriin ang mga live na aplikasyon para sa iyong mga hayop',
  privateContactTitle: 'Pribadong Kontak at Barangay',
  privateContactSubtitle:
    'Ikaw lang ang makakakita nito (RA 10173). Hindi ipinapakita sa publiko.',
  savePrivateProfile: 'I-save ang Profile',
  moderationReportsTitle: 'Iyong Mga Ulat sa Moderasyon',
  moderationReportsSubtitle: 'Status ng mga flag na isinumite mo',
  inReviewBadge: 'Sinusuri',
  lockedRoleBadge: 'Beripikado Lang',
  requestVerificationButton: 'Mag-apply ng Beripikasyon (KYC)',
  verificationPendingBadge: 'Nakabinbin ang KYC',
  roleLockedNotice:
    'Hindi maaaring lumipat ang Adopter nang direkta sa Field Rescuer o Staff ng Shelter. Magpasa muna ng KYC para sa pag-apruba ng admin.',
  adminConsoleTitle: 'Super Admin Console',
  adminConsoleSubtitle: 'Aprubahan ang mga rescuer, shelter staff, at ulat ng moderasyon',
  openAdminButton: 'Buksan ang Admin Panel',
};

export function stringsFor(lang: AppLanguage): LocalizedStrings {
  return lang === AppLanguage.FIL ? FIL_STRINGS : EN_STRINGS;
}
