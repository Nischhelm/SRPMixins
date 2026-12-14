package srpmixins.util;

public interface IIsTicking {
    long srpmixins$getTick();
    void srpmixins$setTick(long tick);
    void srpmixins$tick(int by);
    int srpmixins$getCooldownTicks(int dim);
    void srpmixins$setCooldownTicks(int dim, int ticks);
}
