/**
 * 업적 목록. 달성하면 알림이 뜨고, 보상 스킨이 열린다 (보상은 각 스킨의 Unlock.achievement(...) 에 적혀 있다).
 *
 * 새 업적을 넣으려면: 아래 목록에 한 줄 + current() 에 진행도 계산 + LangTable 에 이름·설명 번역.
 * id 는 저장에 쓰이므로 한 번 정하면 바꾸지 않는다.
 */
enum Achievement {
    //         id             이름              설명                                              목표
    FIRST     ("first",      "첫 출근",         "구역 하나를 배달한다",                              1),
    EARTH     ("earth",      "지구 배달원",     "지구 단계 16구역을 모두 배달한다",                   16),
    ONE_SHOT  ("one_shot",   "한 방에",         "첫 발사에 배달하기 10번",                           10),
    WARP      ("warp",       "지름길 달인",     "웜홀을 지나서 배달하기 10번",                        10),
    NO_THRUST ("no_thrust",  "맨손 배달",       "추진을 한 번도 쓰지 않고 별 3개로 배달한다",          1),
    CLOSE_CALL("close_call", "아슬아슬",        "블랙홀을 스칠 듯 지나서 배달한다",                    1),
    SWALLOWED ("swallowed",  "블랙홀 탐험가",   "블랙홀에 10번 삼켜진다",                             10),
    NEVER_QUIT("never_quit", "포기를 모르는",   "50번 실패한다",                                     50),
    ENDLESS   ("endless",    "끝없는 배달",     "무한 배달에서 20번 배달한다",                        20),
    PERFECT   ("perfect",    "완벽한 단계",     "한 단계의 별 48개를 모두 모은다",                    48),
    SOLAR_TOUR("solar_tour", "태양계 일주",     "태양 단계의 마지막 구역까지 배달한다",                 1),
    ALL_STARS ("all_stars",  "별 수집가",       "태양계 9단계의 별 432개를 모은다",                  432),
    OUTER_TOUR("outer_tour", "외딴 행성 일주",  "세드나 단계의 마지막 구역까지 배달한다",               1),
    DAILY     ("daily",      "매일 배달",       "오늘의 배달을 7일 연속으로 배달한다",                 7);

    final String id, name, desc;
    final int goal;

    Achievement(String id, String name, String desc, int goal) {
        this.id = id;
        this.name = name;
        this.desc = desc;
        this.goal = goal;
    }

    static Achievement byId(String id) {
        for (Achievement a : values()) if (a.id.equals(id)) return a;
        return null;
    }

    /**
     * 지금까지의 진행도 (goal 이상이면 달성).
     * 기록(stats)으로 세는 것과, 구역 진행(progress: 0 = 아직, 1~4 = 별 0~3개로 배달)으로 세는 것이 있다.
     */
    int current(AchievementStore.Stats stats, int[] progress) {
        return switch (this) {
            case FIRST -> stats.get("deliveries") > 0 || delivered(progress, 0, Campaign.COUNT) > 0 ? 1 : 0;
            case EARTH -> delivered(progress, 0, Campaign.STAGES);
            case ONE_SHOT -> stats.get("one_shot");
            case WARP -> stats.get("warp_wins");
            case NO_THRUST -> stats.get("no_thrust");
            case CLOSE_CALL -> stats.get("close_call");
            case SWALLOWED -> stats.get("swallowed");
            case NEVER_QUIT -> stats.get("fails");
            case ENDLESS -> stats.get("endless");
            case PERFECT -> {
                int best = 0;                  // 별을 가장 많이 모은 단계
                for (int c = 0; c < Campaign.CHAPTERS.length; c++) {
                    best = Math.max(best, stars(progress, c * Campaign.STAGES, (c + 1) * Campaign.STAGES));
                }
                yield best;
            }
            case SOLAR_TOUR -> progress[Campaign.SOLAR * Campaign.STAGES - 1] > 0 ? 1 : 0;   // 태양 단계 마지막 구역
            case ALL_STARS -> stars(progress, 0, Campaign.SOLAR * Campaign.STAGES);         // 태양계 9단계만 센다
            case OUTER_TOUR -> progress[Campaign.COUNT - 1] > 0 ? 1 : 0;                     // 세드나 단계 마지막 구역
            case DAILY -> DailyRecords.longestStreak();
        };
    }

    private static int delivered(int[] progress, int from, int to) {
        int n = 0;
        for (int i = from; i < to; i++) if (progress[i] > 0) n++;
        return n;
    }

    private static int stars(int[] progress, int from, int to) {
        int n = 0;
        for (int i = from; i < to; i++) n += Math.max(0, progress[i] - 1);
        return n;
    }
}
