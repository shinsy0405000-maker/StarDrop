import java.awt.image.BufferedImage;

/**
 * 꾸미기 아이템(스킨) 하나. 소포(Skin), 발사대(LauncherSkin), 도착지(GoalSkin)가 모두 이걸 따른다.
 * 스킨 창(SkinPicker)은 이 공통 기능만 써서 세 종류를 똑같이 보여 준다 (인터페이스 + 다형성).
 */
interface Cosmetic {
    /** 저장에 쓰는 이름 (한 번 정하면 바꾸지 않는다) */
    String id();

    /** 화면에 보이는 이름 (한국어. 번역은 Lang.t 로) */
    String title();

    /** 얻는 방법 */
    Unlock unlock();

    /** 스킨 창 카드에 넣을 미리보기 그림 */
    BufferedImage preview(int w, int h);
}
