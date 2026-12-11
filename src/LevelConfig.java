/** 구역에 무엇을 몇 개 넣을지 */
class LevelConfig {
    final String name;
    final int planets, moons, blackHoles, repulsors, wormholes, previewSteps;
    final double minTurn;   // 정답 궤도가 최소 이만큼은 휘어야 한다 (직선으로 풀리는 구역 방지)
    // 외딴 행성(왜소행성) — 세레스 단계부터 나온다. 태양계 9단계에서는 모두 0
    final int ceres, pluto, haumea, eris, sedna;

    LevelConfig(String name, int planets, int moons, int blackHoles, int repulsors, int wormholes, double minTurn, int previewSteps) {
        this(name, planets, moons, blackHoles, repulsors, wormholes, minTurn, previewSteps, new int[5]);
    }

    /** dwarfs = {세레스, 명왕성, 하우메아, 에리스, 세드나} 개수 */
    LevelConfig(String name, int planets, int moons, int blackHoles, int repulsors, int wormholes, double minTurn, int previewSteps, int[] dwarfs) {
        this.name = name;
        this.planets = planets;
        this.moons = moons;
        this.blackHoles = blackHoles;
        this.repulsors = repulsors;
        this.wormholes = wormholes;
        this.minTurn = minTurn;
        this.previewSteps = previewSteps;
        this.ceres = dwarfs[0];
        this.pluto = dwarfs[1];
        this.haumea = dwarfs[2];
        this.eris = dwarfs[3];
        this.sedna = dwarfs[4];
    }
}
