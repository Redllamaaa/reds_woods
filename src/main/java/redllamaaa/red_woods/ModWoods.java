package redllamaaa.red_woods;

public final class ModWoods {
    public static final WoodFamily WILLOW = WoodFamily.create("willow");

    public static void init() {
        for (WoodFamily family : WoodFamily.ALL) {
            family.registerBehaviors();
        }
    }
}