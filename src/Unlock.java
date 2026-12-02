/**
 * 꾸미기(스킨)를 얻는 방법. 소포·발사대·도착지 스킨이 모두 같이 쓴다.
 *
 *   Unlock.free()                    처음부터
 *   Unlock.stars(30)                 구역에서 모은 별이 30개 이상이면
 *   Unlock.achievement(업적)          그 업적을 달성하면
 *   Unlock.paid(5000)                5,000원 후원 코드 (지금은 숨김, SELL_PAID 참고)
 */
final class Unlock {
    enum Kind { FREE, STARS, PAID, ACHIEVEMENT }

    /**
     * 유료 스킨을 게임에 보일까.
     * false 면 스킨 창에 나오지 않고 살 수도 없다 (코드, 서버, 코드 확인은 그대로 남겨 둠).
     * 다시 팔고 싶으면 true 로 바꾸면 된다.
     */
    static final boolean SELL_PAID = false;

    final Kind kind;
    final int need;                    // STARS: 별 개수, PAID: 원
    final Achievement achievement;     // ACHIEVEMENT: 어떤 업적

    private Unlock(Kind kind, int need, Achievement achievement) {
        this.kind = kind;
        this.need = need;
        this.achievement = achievement;
    }

    static Unlock free() { return new Unlock(Kind.FREE, 0, null); }
    static Unlock stars(int count) { return new Unlock(Kind.STARS, count, null); }
    static Unlock paid(int won) { return new Unlock(Kind.PAID, won, null); }
    static Unlock achievement(Achievement a) { return new Unlock(Kind.ACHIEVEMENT, 0, a); }

    /** 스킨 창에 보일까 (숨긴 유료 스킨은 이미 연 경우에만 보인다) */
    boolean shown(boolean alreadyOpen) {
        return kind != Kind.PAID || SELL_PAID || alreadyOpen;
    }
}
