import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { onAuthStateChanged, signInWithPopup, signOut, type User } from 'firebase/auth';
import {
  BarChart3,
  ClipboardList,
  HandHeart,
  Info,
  MessageCircle,
  PawPrint,
  Phone,
  ShieldCheck,
  Siren,
  User as UserIcon,
} from 'lucide-react';
import { LiveChatSheet } from './components/ChatAndPassportSheets';
import {
  BottomSheet,
  EmergencySosSheet,
  SyncStatusPill,
} from './components/CommonComponents';
import { ErrorBoundary } from './components/ErrorBoundary';
import { AppLanguage, stringsFor } from './data/i18n';
import {
  isApprovedAdminMetadata,
  isRescuerOrShelter,
  resolveApprovedRoles,
  safePersona,
  UserPersona,
  type AdoptionApplication,
  type AnimalProfile,
  type ChatMessage,
  type CommunityPantry,
  type ContentReport,
  type DonationRecord,
  type LostFoundPost,
  type MedicalRecord,
  type PantryPledge,
  type ShiftSignup,
  type StrayReport,
  type UserProfile,
  type VerificationRequest,
  type VolunteerShift,
} from './data/models';
import { SagipRepository } from './data/repository';
import { useDarkMode } from './hooks/useDarkMode';
import { useOnlineStatus } from './hooks/useOnlineStatus';
import { usePWAInstall } from './hooks/usePWAInstall';
import { auth, googleProvider, userFriendlyFirestoreMessage } from './lib/firebase';
import { AboutScreen } from './screens/AboutScreen';
import { AdminPanelScreen } from './screens/AdminPanelScreen';
import { AdoptScreen } from './screens/AdoptScreen';
import { AnalyticsKycScreen } from './screens/AnalyticsKycScreen';
import { AuthScreen } from './screens/AuthScreen';
import { DonateHubScreen } from './screens/DonateHubScreen';
import { AdoptionPipelineScreen, ProfileDeskScreen } from './screens/ProfileDeskScreen';
import { RescueScreen } from './screens/RescueScreen';
import { SafetyScreen } from './screens/SafetyScreen';

type TabId = 'ADOPT' | 'RESCUE' | 'VOLUNTEER' | 'SAFETY' | 'PIPELINE' | 'ANALYTICS' | 'DESK';

const LANG_STORAGE_KEY = 'sagip_language';
const PERSONA_STORAGE_KEY = 'sagip_persona';

function SagipAppShell() {
  const isOnline = useOnlineStatus();
  const { isDark, toggleDark } = useDarkMode();
  const { canPromptInstall, isIOS, isStandalone, promptInstall } = usePWAInstall();

  const [authUser, setAuthUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [authBusy, setAuthBusy] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);

  const [language, setLanguage] = useState<AppLanguage>(() => {
    const saved = window.localStorage.getItem(LANG_STORAGE_KEY);
    return saved === AppLanguage.FIL ? AppLanguage.FIL : AppLanguage.EN;
  });
  const strings = useMemo(() => stringsFor(language), [language]);

  const [userProfile, setUserProfile] = useState<UserProfile | null>(null);
  const [activeTab, setActiveTab] = useState<TabId>('ADOPT');
  const [adminPanelOpen, setAdminPanelOpen] = useState(false);
  const [sosOpen, setSosOpen] = useState(false);
  const [aboutOpen, setAboutOpen] = useState(false);
  const [chatOpen, setChatOpen] = useState(false);
  const [chatThread, setChatThread] = useState('community-help');

  const [animals, setAnimals] = useState<AnimalProfile[]>([]);
  const [strayReports, setStrayReports] = useState<StrayReport[]>([]);
  const [myApplications, setMyApplications] = useState<AdoptionApplication[]>([]);
  const [incomingApplications, setIncomingApplications] = useState<AdoptionApplication[]>([]);
  const [shifts, setShifts] = useState<VolunteerShift[]>([]);
  const [shiftSignups, setShiftSignups] = useState<ShiftSignup[]>([]);
  const [pantries, setPantries] = useState<CommunityPantry[]>([]);
  const [pantryPledges, setPantryPledges] = useState<PantryPledge[]>([]);
  const [lostFoundPosts, setLostFoundPosts] = useState<LostFoundPost[]>([]);
  const [donations, setDonations] = useState<DonationRecord[]>([]);
  const [medicalRecords, setMedicalRecords] = useState<MedicalRecord[]>([]);
  const [chatMessages, setChatMessages] = useState<ChatMessage[]>([]);
  const [myModerationReports, setMyModerationReports] = useState<ContentReport[]>([]);
  const [myVerificationRequests, setMyVerificationRequests] = useState<VerificationRequest[]>([]);

  // Super Admin strictly sagippaws@gmail.com
  const [adminKycQueue, setAdminKycQueue] = useState<VerificationRequest[]>([]);
  const [adminUsers, setAdminUsers] = useState<UserProfile[]>([]);
  const [adminFlags, setAdminFlags] = useState<ContentReport[]>([]);

  const [toast, setToast] = useState<string | null>(null);
  const toastTimer = useRef<number | null>(null);
  const showToast = useCallback((msg: string) => {
    setToast(msg);
    if (toastTimer.current) window.clearTimeout(toastTimer.current);
    toastTimer.current = window.setTimeout(() => setToast(null), 3200);
  }, []);

  const isSuperAdmin = useMemo(() => isApprovedAdminMetadata(authUser?.email), [authUser?.email]);

  const approvedRoles = useMemo(
    () => resolveApprovedRoles(userProfile?.approvedRoles),
    [userProfile?.approvedRoles],
  );

  // Never trust cached elevated persona until server approvedRoles confirms it.
  const activePersona = useMemo(() => {
    const serverPersona = safePersona(userProfile?.persona);
    if (approvedRoles.has(serverPersona)) return serverPersona;
    return UserPersona.ADOPTER;
  }, [userProfile?.persona, approvedRoles]);

  const isRescuerShelterMode =
    isRescuerOrShelter(activePersona) && approvedRoles.has(activePersona);

  const canDispatch =
    approvedRoles.has(UserPersona.RESCUER) || approvedRoles.has(UserPersona.SHELTER_STAFF);
  const canManageShelter = approvedRoles.has(UserPersona.SHELTER_STAFF);

  // Auth listener
  useEffect(() => {
    const unsub = onAuthStateChanged(auth, async (user) => {
      setAuthUser(user);
      setAuthReady(true);
      if (user) {
        try {
          await SagipRepository.ensureUserProfile(user.displayName);
          void SagipRepository.seedInitialCommunityDataIfEmpty();
        } catch (err) {
          showToast(userFriendlyFirestoreMessage(err));
        }
      } else {
        setUserProfile(null);
        setAdminPanelOpen(false);
        setAnimals([]);
        setStrayReports([]);
        setMyApplications([]);
        setIncomingApplications([]);
        setShifts([]);
        setShiftSignups([]);
        setPantries([]);
        setPantryPledges([]);
        setLostFoundPosts([]);
        setDonations([]);
        setMedicalRecords([]);
        setChatMessages([]);
        setMyModerationReports([]);
        setMyVerificationRequests([]);
        setAdminKycQueue([]);
        setAdminUsers([]);
        setAdminFlags([]);
      }
    });
    return () => unsub();
  }, [showToast]);

  // Firestore real-time subscriptions gated on authUser
  useEffect(() => {
    if (!authUser) return;
    const uid = authUser.uid;
    const onErr = (err: unknown) => {
      console.warn('Firestore stream warning:', userFriendlyFirestoreMessage(err));
    };

    const unsubs = [
      SagipRepository.observeUserProfile(uid, setUserProfile, onErr),
      SagipRepository.observeAnimals(setAnimals, onErr),
      SagipRepository.observeStrayReports(setStrayReports, onErr),
      SagipRepository.observeMyApplications(uid, setMyApplications, onErr),
      SagipRepository.observeShelterIncomingApplications(uid, setIncomingApplications, onErr),
      SagipRepository.observeVolunteerShifts(setShifts, onErr),
      SagipRepository.observeMyShiftSignups(uid, setShiftSignups, onErr),
      SagipRepository.observePantries(setPantries, onErr),
      SagipRepository.observeMyPantryPledges(uid, setPantryPledges, onErr),
      SagipRepository.observeLostFoundPosts(setLostFoundPosts, onErr),
      SagipRepository.observeDonations(setDonations, onErr),
      SagipRepository.observeMedicalRecords(setMedicalRecords, onErr),
      SagipRepository.observeChatMessages(uid, setChatMessages, onErr),
      SagipRepository.observeMyModerationReports(uid, setMyModerationReports, onErr),
      SagipRepository.observeMyVerificationRequests(uid, setMyVerificationRequests, onErr),
    ];

    if (isApprovedAdminMetadata(authUser.email)) {
      unsubs.push(
        SagipRepository.observeAllVerificationRequests(setAdminKycQueue, onErr),
        SagipRepository.observeAllUsers(setAdminUsers, onErr),
        SagipRepository.observeAllModerationReports(setAdminFlags, onErr),
      );
    }

    return () => {
      unsubs.forEach((u) => u());
    };
  }, [authUser]);

  // Sync tab selection when switching modes
  useEffect(() => {
    if (isRescuerShelterMode && (activeTab === 'VOLUNTEER' || activeTab === 'SAFETY')) {
      setActiveTab('RESCUE');
    } else if (!isRescuerShelterMode && (activeTab === 'PIPELINE' || activeTab === 'ANALYTICS')) {
      setActiveTab('ADOPT');
    }
  }, [isRescuerShelterMode, activeTab]);

  // Cache language & safe persona
  useEffect(() => {
    window.localStorage.setItem(LANG_STORAGE_KEY, language);
  }, [language]);
  useEffect(() => {
    window.localStorage.setItem(PERSONA_STORAGE_KEY, activePersona);
  }, [activePersona]);

  const handleSignIn = async () => {
    setAuthBusy(true);
    setAuthError(null);
    try {
      await signInWithPopup(auth, googleProvider);
    } catch (err) {
      setAuthError(userFriendlyFirestoreMessage(err));
    } finally {
      setAuthBusy(false);
    }
  };

  const handleSignOut = async () => {
    try {
      await signOut(auth);
      showToast('Signed out.');
    } catch (err) {
      showToast(userFriendlyFirestoreMessage(err));
    }
  };

  const toggleLanguage = () => {
    setLanguage((prev) => (prev === AppLanguage.EN ? AppLanguage.FIL : AppLanguage.EN));
  };

  const openChat = (threadKey: string) => {
    setChatThread(threadKey);
    setChatOpen(true);
  };

  const wrap = useCallback(
    async <T,>(fn: () => Promise<T>, successMsg?: string): Promise<T | undefined> => {
      try {
        const res = await fn();
        if (successMsg) showToast(successMsg);
        return res;
      } catch (err) {
        showToast(userFriendlyFirestoreMessage(err));
        throw err;
      }
    },
    [showToast],
  );

  const navItems = useMemo(() => {
    if (isRescuerShelterMode) {
      return [
        { id: 'RESCUE' as TabId, label: strings.tabDispatch, icon: Siren },
        { id: 'ADOPT' as TabId, label: strings.tabAnimals, icon: PawPrint },
        { id: 'PIPELINE' as TabId, label: strings.tabPipeline, icon: ClipboardList },
        { id: 'ANALYTICS' as TabId, label: strings.tabAnalytics, icon: BarChart3 },
        { id: 'DESK' as TabId, label: strings.tabDesk, icon: UserIcon },
      ];
    }
    return [
      { id: 'ADOPT' as TabId, label: strings.tabAdopt, icon: PawPrint },
      { id: 'RESCUE' as TabId, label: strings.tabRescue, icon: Siren },
      { id: 'VOLUNTEER' as TabId, label: 'Donation', icon: HandHeart },
      { id: 'SAFETY' as TabId, label: strings.tabSafety, icon: ShieldCheck },
      { id: 'DESK' as TabId, label: strings.tabDesk, icon: UserIcon },
    ];
  }, [isRescuerShelterMode, strings]);

  if (!authReady) {
    return (
      <div className="flex min-h-[100dvh] items-center justify-center bg-[var(--sagip-bg)]">
        <p className="font-display text-lg font-bold text-[var(--sagip-primary)]">SagipPaws…</p>
      </div>
    );
  }

  if (!authUser) {
    return (
      <>
        <AuthScreen
          isBusy={authBusy}
          errorMessage={authError}
          onSignIn={() => void handleSignIn()}
          onOpenEmergencyHotlines={() => setSosOpen(true)}
        />
        <EmergencySosSheet open={sosOpen} onClose={() => setSosOpen(false)} />
      </>
    );
  }

  const displayName = userProfile?.displayName || authUser.displayName || 'Community Member';
  const myReports = strayReports.filter((r) => r.reporterId === authUser.uid);
  const activeRescueCount = strayReports.filter((r) => r.status !== 'AT_SHELTER').length;

  return (
    <div className="flex min-h-[100dvh] bg-[var(--sagip-bg)] text-[var(--sagip-on-bg)]">
      {/* Desktop / Tablet Navigation Rail */}
      <aside className="hidden sm:flex sm:w-20 sm:shrink-0 sm:flex-col sm:items-center sm:border-r sm:border-[var(--sagip-outline-variant)] sm:bg-[var(--sagip-surface-card)] sm:py-4 sm:gap-2">
        <img
          src="/assets/images/img_launcher_sagippaws_1798126903027.jpg"
          alt="SagipPaws"
          className="mb-2 h-10 w-10 rounded-xl object-cover"
        />
        {navItems.map((item) => {
          const Icon = item.icon;
          const active = !adminPanelOpen && activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => {
                setAdminPanelOpen(false);
                setActiveTab(item.id);
              }}
              className={`flex w-16 flex-col items-center gap-1 rounded-2xl py-2.5 text-[10px] font-bold transition ${
                active
                  ? 'bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                  : 'text-[var(--sagip-muted)] hover:bg-[var(--sagip-surface-low)]'
              }`}
            >
              <Icon className="h-5 w-5" />
              <span className="truncate">{item.label}</span>
            </button>
          );
        })}
      </aside>

      {/* Main Column */}
      <div className="flex min-w-0 flex-1 flex-col">
        {/* Sticky Top App Bar */}
        <header className="pt-safe sticky top-0 z-30 border-b border-[var(--sagip-outline-variant)] bg-[var(--sagip-bg)]/95 backdrop-blur-md">
          <div className="mx-auto flex h-14 max-w-2xl items-center justify-between gap-2 px-4">
            <div className="flex min-w-0 items-center gap-2">
              <h1 className="font-display truncate text-xl font-bold text-[var(--sagip-primary)]">
                SagipPaws
              </h1>
              <SyncStatusPill isOnline={isOnline} />
            </div>

            <div className="flex shrink-0 items-center gap-1.5">
              <button
                type="button"
                onClick={toggleLanguage}
                aria-label="Toggle language"
                className="min-h-9 rounded-full border border-[var(--sagip-outline)] bg-[var(--sagip-surface-card)] px-2.5 text-[11px] font-bold text-[var(--sagip-on-bg)]"
              >
                {language}
              </button>
              <button
                type="button"
                onClick={() => openChat('community-help')}
                aria-label="Live Chat"
                className="flex h-9 w-9 items-center justify-center rounded-full bg-[var(--sagip-surface-container)] text-[var(--sagip-primary)]"
              >
                <MessageCircle className="h-4.5 w-4.5" />
              </button>
              <button
                type="button"
                onClick={() => setAboutOpen(true)}
                aria-label="About SagipPaws"
                className="flex h-9 w-9 items-center justify-center rounded-full bg-[var(--sagip-surface-container)] text-[var(--sagip-on-bg)]"
              >
                <Info className="h-4.5 w-4.5" />
              </button>
              <button
                type="button"
                onClick={() => setSosOpen(true)}
                aria-label="SOS Emergency Hotlines"
                className="inline-flex h-9 items-center gap-1 rounded-full bg-[var(--sagip-error)] px-2.5 text-[11px] font-bold text-[var(--sagip-on-error)]"
              >
                <Phone className="h-3.5 w-3.5" />
                <span>SOS</span>
              </button>
            </div>
          </div>
        </header>

        {/* Scrollable Content */}
        <main className="mx-auto w-full max-w-2xl flex-1 px-4 pt-4 pb-20 sm:pb-6">
          {adminPanelOpen ? (
            <AdminPanelScreen
              isSuperAdmin={isSuperAdmin}
              verificationRequests={adminKycQueue}
              allUsers={adminUsers}
              moderationReports={adminFlags}
              onBack={() => setAdminPanelOpen(false)}
              onReviewKyc={async (input) => {
                await wrap(
                  () => SagipRepository.reviewVerificationRequest(input),
                  `KYC ${input.decision.toLowerCase()}.`,
                );
              }}
              onSetUserRoles={async (uid, roles) => {
                await wrap(
                  () => SagipRepository.setUserApprovedRoles(uid, roles),
                  'Approved roles updated.',
                );
              }}
              onResolveFlag={async (id, decision) => {
                await wrap(
                  () => SagipRepository.resolveModerationReport(id, decision),
                  `Flag marked ${decision.toLowerCase()}.`,
                );
              }}
            />
          ) : (
            <>
              {activeTab === 'ADOPT' && (
                <AdoptScreen
                  strings={strings}
                  currentUserId={authUser.uid}
                  displayName={displayName}
                  animals={animals}
                  myApplications={myApplications}
                  lostFoundPosts={lostFoundPosts}
                  medicalRecords={medicalRecords}
                  activeRescueCount={activeRescueCount}
                  pantryCount={pantries.length}
                  canManageShelter={canManageShelter}
                  onSubmitApplication={async (input) => {
                    await wrap(
                      () => SagipRepository.submitAdoptionApplication(input),
                      'Adoption application submitted!',
                    );
                  }}
                  onUpdateAnimalStatus={async (id, status) => {
                    await wrap(
                      () => SagipRepository.updateAnimalStatus(id, status),
                      'Animal status updated.',
                    );
                  }}
                  onAddMedicalRecord={async (input) => {
                    await wrap(
                      () => SagipRepository.addMedicalRecord(input),
                      'Medical record saved.',
                    );
                  }}
                  onSubmitLostFound={async (input) => {
                    await wrap(
                      () => SagipRepository.submitLostFoundPost(input),
                      'Lost & Found post published.',
                    );
                  }}
                  onMarkReunited={async (id) => {
                    await wrap(
                      () => SagipRepository.markLostFoundReunited(id),
                      'Marked as reunited!',
                    );
                  }}
                  onOpenChat={openChat}
                />
              )}

              {activeTab === 'RESCUE' && (
                <RescueScreen
                  strings={strings}
                  currentUserId={authUser.uid}
                  canDispatch={canDispatch}
                  strayReports={strayReports}
                  onSubmitStrayReport={async (input) => {
                    await wrap(
                      () => SagipRepository.submitStrayReport(input),
                      'Stray alert broadcasted!',
                    );
                  }}
                  onClaimRescue={async (id) => {
                    await wrap(
                      () => SagipRepository.claimRescueDispatch(id),
                      'Rescue dispatch claimed!',
                    );
                  }}
                  onAdvanceStatus={async (id, next) => {
                    await wrap(
                      () => SagipRepository.advanceRescueStatus(id, next),
                      'Rescue status updated.',
                    );
                  }}
                  onFlagReport={async (id, reason, details) => {
                    await wrap(
                      () => SagipRepository.flagStrayReport(id, reason, details),
                      'Flag submitted for admin review.',
                    );
                  }}
                  onToast={showToast}
                />
              )}

              {activeTab === 'VOLUNTEER' && (
                <DonateHubScreen
                  strings={strings}
                  displayName={displayName}
                  donations={donations}
                  shifts={shifts}
                  shiftSignups={shiftSignups}
                  pantries={pantries}
                  pantryPledges={pantryPledges}
                  onSubmitDonation={async (input) => {
                    await wrap(
                      () => SagipRepository.submitDonation(input),
                      'Donation pledge logged!',
                    );
                  }}
                  onJoinShift={async (shift) => {
                    await wrap(() => SagipRepository.joinShift(shift), 'Joined volunteer shift!');
                  }}
                  onLeaveShift={async (shiftId) => {
                    await wrap(() => SagipRepository.leaveShift(shiftId), 'Left volunteer shift.');
                  }}
                  onPledgePantry={async (pantry, item, qty) => {
                    await wrap(
                      () => SagipRepository.pledgeToPantry(pantry, item, qty),
                      'Pantry pledge recorded!',
                    );
                  }}
                />
              )}

              {activeTab === 'SAFETY' && (
                <SafetyScreen
                  strings={strings}
                  language={language}
                  isOnline={isOnline}
                  onSubmitModerationReport={async (input) => {
                    await wrap(
                      () => SagipRepository.submitModerationReport(input),
                      'Safety report sent to Super Admin.',
                    );
                  }}
                />
              )}

              {activeTab === 'PIPELINE' && (
                <AdoptionPipelineScreen
                  strings={strings}
                  incomingApplications={incomingApplications}
                  onUpdateApplicationStatus={async (id, status, note) => {
                    await wrap(
                      () => SagipRepository.updateApplicationStatus(id, status, note),
                      `Application marked ${status.toLowerCase()}.`,
                    );
                  }}
                />
              )}

              {activeTab === 'ANALYTICS' && (
                <AnalyticsKycScreen
                  strings={strings}
                  animals={animals}
                  strayReports={strayReports}
                  donations={donations}
                  medicalRecords={medicalRecords}
                  verificationRequests={myVerificationRequests}
                  onSubmitKyc={async (input) => {
                    const res = await wrap(() => SagipRepository.submitVerificationRequest(input));
                    if (!res) throw new Error('Submission failed.');
                    return res;
                  }}
                  onToast={showToast}
                />
              )}

              {activeTab === 'DESK' && (
                <ProfileDeskScreen
                  strings={strings}
                  language={language}
                  isDark={isDark}
                  isSuperAdmin={isSuperAdmin}
                  userEmail={authUser.email ?? ''}
                  userProfile={userProfile}
                  activePersona={activePersona}
                  myReports={myReports}
                  myApplications={myApplications}
                  shiftSignups={shiftSignups}
                  pantryPledges={pantryPledges}
                  myModerationReports={myModerationReports}
                  verificationRequests={myVerificationRequests}
                  canPromptInstall={canPromptInstall}
                  isIOS={isIOS}
                  isStandalone={isStandalone}
                  onInstallPwa={() => void promptInstall()}
                  onToggleLanguage={toggleLanguage}
                  onToggleDark={toggleDark}
                  onSwitchPersona={async (persona) => {
                    await wrap(
                      () => SagipRepository.updateUserPersona(persona, userProfile?.approvedRoles),
                      `Switched to ${persona}.`,
                    );
                  }}
                  onSavePrivateProfile={async (fields) => {
                    await wrap(
                      () => SagipRepository.updatePrivateProfile(fields),
                      'Private profile saved.',
                    );
                  }}
                  onPublishAnimal={async (input) => {
                    await wrap(() => SagipRepository.createAnimal(input), 'Pet listing published!');
                  }}
                  onSubmitKyc={async (input) => {
                    const res = await wrap(() => SagipRepository.submitVerificationRequest(input));
                    if (!res) throw new Error('Submission failed.');
                    return res;
                  }}
                  onOpenAdminPanel={() => setAdminPanelOpen(true)}
                  onOpenChat={openChat}
                  onSignOut={() => void handleSignOut()}
                  onToast={showToast}
                />
              )}
            </>
          )}
        </main>

        {/* Mobile Bottom Navigation Bar */}
        <nav
          aria-label="Primary navigation"
          className="pb-safe fixed inset-x-0 bottom-0 z-30 border-t border-[var(--sagip-outline-variant)] bg-[var(--sagip-surface-card)]/95 backdrop-blur-md sm:hidden"
        >
          <div className="mx-auto grid max-w-lg grid-cols-5 px-1 py-1.5">
            {navItems.map((item) => {
              const Icon = item.icon;
              const active = !adminPanelOpen && activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => {
                    setAdminPanelOpen(false);
                    setActiveTab(item.id);
                  }}
                  className="flex min-h-12 flex-col items-center justify-center gap-0.5 rounded-2xl transition active:scale-95"
                >
                  <span
                    className={`flex h-7 w-12 items-center justify-center rounded-full transition ${
                      active
                        ? 'bg-[var(--sagip-primary-container)] text-[var(--sagip-on-primary-container)]'
                        : 'text-[var(--sagip-muted)]'
                    }`}
                  >
                    <Icon className="h-4.5 w-4.5" />
                  </span>
                  <span
                    className={`truncate text-[10px] font-bold ${
                      active ? 'text-[var(--sagip-primary)]' : 'text-[var(--sagip-muted)]'
                    }`}
                  >
                    {item.label}
                  </span>
                </button>
              );
            })}
          </div>
        </nav>
      </div>

      {/* Global Toast */}
      {toast && (
        <div className="pointer-events-none fixed inset-x-0 bottom-20 z-[60] flex justify-center px-4 sm:bottom-6">
          <div className="max-w-sm rounded-2xl bg-[#1C211E] px-4 py-2.5 text-center text-xs font-semibold text-white shadow-xl dark:bg-[#EBF2EE] dark:text-[#0F1613]">
            {toast}
          </div>
        </div>
      )}

      {/* Global Sheets */}
      <EmergencySosSheet open={sosOpen} onClose={() => setSosOpen(false)} />

      <BottomSheet
        open={aboutOpen}
        onClose={() => setAboutOpen(false)}
        title={strings.aboutTitle}
        subtitle="SagipPaws Web App / PWA"
      >
        <AboutScreen strings={strings} />
      </BottomSheet>

      <LiveChatSheet
        open={chatOpen}
        onClose={() => setChatOpen(false)}
        currentUserId={authUser.uid}
        messages={chatMessages}
        initialThread={chatThread}
        onSendMessage={async (threadKey, text) => {
          await wrap(() =>
            SagipRepository.sendChatMessage({
              senderName: displayName,
              threadKey,
              text,
            }),
          );
        }}
        onMarkRead={(id) => void SagipRepository.markMessageRead(id)}
      />
    </div>
  );
}

export default function App() {
  return (
    <ErrorBoundary>
      <SagipAppShell />
    </ErrorBoundary>
  );
}
