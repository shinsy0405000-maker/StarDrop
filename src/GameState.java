import javax.swing.JPanel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 게임 화면이 가진 모든 상태(변수)를 모아 둔 맨 아래 층.
 *
 * 게임 본체는 기능별로 층을 나눠, 위 층이 아래 층을 상속해서 변수와 기능을 그대로 쓴다 (아래 → 위):
 *   GameState      상태 변수 (이 파일)
 *   WorldPainter   우주 화면: 천체, 별, 조준선, 소포       (배경 한 장은 BackgroundPainter)
 *   HudPainter     게임 화면 위 정보: 운송장, 도구 버튼, 연료, 안내
 *   TitlePainter   처음 화면
 *   PanelPainter   구역 목록, 배달 완료 영수증
 *   ScreenPainter  한 프레임을 그리는 순서, 화면 효과
 *   Flight         비행 진행: 발사, 물리 한 스텝, 도착·충돌
 *   Controls       마우스·키보드 입력
 *   StarDrop       화면 전환, 구역 불러오기, 창 열기, main
 * 버튼을 누르면 실행할 동작(다시 조준, 구역 목록 등)은 맨 위 StarDrop 이 만들고,
 * 아래 층에서는 abstract 로 이름만 정해 둔다.
 */
abstract class GameState extends JPanel {
    private static final long serialVersionUID = 1L;

    // 진행 상태
    protected static final int LOADING = 0, AIM = 1, FLY = 2, DEAD = 3, ARRIVE = 4, WIN = 5, DEMO_WAIT = 6;
    protected int state = LOADING;
    protected boolean demo;                 // 처음 화면 뒤에서 정답을 자동으로 쏘는 시범
    protected boolean titleOpen, levelsOpen;
    protected boolean endless;              // 무한 배달 모드인가
    protected int levelIndex;               // 캠페인 224구역 중 몇 번째인가 (단계 = levelIndex / 16)
    protected int listChapter;              // 구역 목록에서 보고 있는 단계
    protected long endlessSeed;
    protected boolean daily;                // 오늘의 배달 모드인가
    protected int dailyDate;                // 오늘의 배달 날짜 (20261211)
    protected boolean dailyNewBest;         // 방금 배달로 오늘 최고 기록이 바뀌었나
    protected boolean copied;               // 결과 복사 버튼을 눌렀나 (버튼 글자를 "복사했어요"로)
    // 무한 배달 한 판 (목숨 3개. 다 잃으면 판이 끝나고 연속 배달 수가 랭킹에 남는다)
    protected static final int LIVES = 3;
    protected int lives = LIVES;            // 남은 목숨
    protected int runScore, runStars;       // 이번 판에서 연속으로 배달한 구역 수, 모은 별
    protected boolean runOpen;              // 판이 끝나서 결과(랭킹) 판이 열려 있나
    protected boolean runRecorded;          // 이번 판 기록을 이미 랭킹에 넣었나
    protected int runRank;                  // 이번 판 순위 (0 = 10위 밖)
    protected transient Level level;
    protected int loadTicket;               // 마지막으로 요청한 구역 번호
    protected final int[] progress = new int[Campaign.COUNT];   // 0 = 아직, 1~4 = 별 0~3개로 배달함

    // 조준과 비행
    protected double aimAngle, aimPower = 0.5;
    protected Skin skin = Skin.CLASSIC;                                        // 고른 소포 스킨
    protected LauncherSkin launcher = LauncherSkin.CLASSIC;                    // 고른 발사대 스킨
    protected GoalSkin goal = GoalSkin.CLASSIC;                                // 고른 도착지 스킨
    protected boolean previewDirty = true;
    protected transient Ship ship;
    protected double prevX, prevY;          // 한 스텝 전 위치 (부드럽게 그리기 위해)
    protected double stepDebt;              // 아직 계산하지 않은 시간
    protected double fuel = Rules.FUEL;
    protected boolean thrusting, mouseDown, armed, showHint, spaceDown;
    // 키보드 조준: 지금 누르고 있는 방향키들 (여러 개를 동시에 누를 수 있다)
    protected boolean leftHeld, rightHeld, upHeld, downHeld, shiftHeld;
    protected double holdTime;              // 방향키를 누르고 있은 시간
    protected final boolean[] gotStar = new boolean[3];
    protected final double[] gotStarAt = new double[3];
    protected int tries;
    protected double waitTimer;             // 실패/성공 뒤 잠깐 기다리는 시간
    protected String tip;                   // 구역 첫 화면의 안내 문구 (첫 발사 때 사라짐)
    protected boolean warpedThisShot;       // 이번 발사에서 웜홀을 지났나 (업적용)
    protected boolean closeCall;            // 이번 발사에서 블랙홀을 스칠 듯 지났나 (업적용)
    protected final transient Notices notices = new Notices();               // 오른쪽 위에 뜨는 알림

    // 그리기용 자료
    protected final transient List<double[]> trail = new ArrayList<>();      // 날아간 자취 (null = 웜홀로 끊긴 곳)
    protected transient List<double[]> ghost = new ArrayList<>();            // 직전 실패의 자취
    protected final transient List<double[]> preview = new ArrayList<>();    // 조준 예측 점
    protected int previewEnd;
    protected final transient List<Particle> particles = new ArrayList<>();
    protected final transient List<Object[]> floaters = new ArrayList<>();   // 떠오르는 글자 {글, x, y, 남은 시간, 색}
    // 미리 그려 두는 그림 (CachedImage: 창 크기나 구역이 바뀔 때만 새로 그린다)
    protected final transient CachedImage background = new CachedImage();   // 배경: 성운, 별, 휘어진 격자
    protected final transient CachedImage titleLayer = new CachedImage();   // 처음 화면: 그라데이션, 제목, 설명, 조작 안내
    protected transient List<Widget> titleButtons = new ArrayList<>();      // 처음 화면 그림을 만들 때 같이 만든 버튼들
    protected double anim, shake;
    protected long lastNanos = System.nanoTime();
    protected final Random fx = new Random();
    protected int fps, fpsFrames;
    protected double fpsTime;
    protected boolean showFps;
    protected double fadeStart = -10;       // 새 구역이 나타난 시각 (검은 화면에서 밝아지는 효과)
    protected boolean bloomOn = true;       // 빛 번짐 효과 (F4 로 끄고 켠다. 느린 컴퓨터용)

    // 화면 배치
    protected double viewScale = 1, viewX, viewY;                            // 게임 세계 → 화면
    protected double mouseX = -1, mouseY = -1;                               // 화면 좌표
    protected transient List<Widget> widgets = new ArrayList<>();            // 지난번에 그린 버튼들

    // ------------------------------------------------------------ 버튼이 부르는 동작 (StarDrop 이 구현)
    protected abstract void retry();
    protected abstract void showLevels();
    protected abstract void showTitle();
    protected abstract void startCampaign(int index);
    protected abstract void startEndless();
    protected abstract void nextLevel();
    protected abstract void openBugReport();
    protected abstract void openDonate();
    protected abstract void openLanguage();
    protected abstract void openSkins();
    protected abstract void openAchievements();
    protected abstract void openRanking();
    protected abstract void startDaily();
    protected abstract void copyDaily();
    protected abstract void finishRun();        // 무한 배달 판을 끝내고 결과를 보여 준다

    /** 지금 열려 있는 스킨 전부 (숨긴 유료 스킨은 빼고). 배달 뒤 새로 열린 스킨을 알리는 데 쓴다 */
    protected java.util.Set<Cosmetic> openCosmetics() {
        java.util.Set<Cosmetic> out = new java.util.HashSet<>();
        int stars = totalStars();
        for (Cosmetic[] kind : new Cosmetic[][]{Skin.values(), LauncherSkin.values(), GoalSkin.values()}) {
            for (Cosmetic c : kind) {
                if (c.unlock().kind != Unlock.Kind.PAID && SkinStore.unlocked(c, stars)) out.add(c);
            }
        }
        return out;
    }

    /** 새로 달성한 업적과 새로 열린 스킨을 알림으로 띄운다 */
    protected void announce(List<Achievement> fresh, java.util.Set<Cosmetic> before) {
        for (Achievement a : fresh) {
            notices.add(Lang.f("업적 달성: %s", Lang.t(a.name)), Lang.t(a.desc), Ui.AMBER, 5.5, this::openAchievements);
        }
        if (before == null) return;
        for (Cosmetic c : openCosmetics()) {
            if (!before.contains(c)) {
                notices.add(Lang.f("새 스킨: %s", Lang.t(c.title())), Lang.t("눌러서 스킨 창 열기"), Ui.MINT, 5.5, this::openSkins);
            }
        }
    }

    /** 아직 배달하지 않은 첫 구역 (전부 했으면 0) */
    protected int firstUndone() {
        for (int i = 0; i < progress.length; i++) if (progress[i] == 0) return i;
        return 0;
    }

    /** 모든 구역에서 모은 별 (스킨을 여는 데 쓴다) */
    protected int totalStars() {
        int n = 0;
        for (int p : progress) n += Math.max(0, p - 1);
        return n;
    }

    protected int starCount() {
        int n = 0;
        for (boolean got : gotStar) if (got) n++;
        return n;
    }

    // ------------------------------------------------------------ 입력
    /** 화면 위 버튼이 열려 있어 게임 조작을 막아야 하는가 */
    protected boolean overlayOpen() {
        return titleOpen || levelsOpen || state == WIN || runOpen;
    }
}
