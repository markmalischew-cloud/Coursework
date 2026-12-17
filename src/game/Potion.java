package game;

public final class Potion extends Item {
    private final PotionKind kind;

    public Potion(PotionKind kind) {
        super(kind.title, kind.price);
        this.kind = kind;
    }
    public PotionKind kind() { return kind; }
    @Override public String describe() { return kind.text; }
}
