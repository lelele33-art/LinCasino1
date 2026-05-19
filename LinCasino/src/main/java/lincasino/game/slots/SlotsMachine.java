package lincasino.game.slots;

import org.bukkit.entity.ItemFrame;

public class SlotsMachine {

    private final ItemFrame frame1;
    private final ItemFrame frame2;
    private final ItemFrame frame3;

    private boolean spinning;

    public SlotsMachine(ItemFrame frame1,
                        ItemFrame frame2,
                        ItemFrame frame3) {

        this.frame1 = frame1;
        this.frame2 = frame2;
        this.frame3 = frame3;

        this.spinning = false;
    }

    public ItemFrame getFrame1() {
        return frame1;
    }

    public ItemFrame getFrame2() {
        return frame2;
    }

    public ItemFrame getFrame3() {
        return frame3;
    }

    public boolean isSpinning() {
        return spinning;
    }

    public void setSpinning(boolean spinning) {
        this.spinning = spinning;
    }
}