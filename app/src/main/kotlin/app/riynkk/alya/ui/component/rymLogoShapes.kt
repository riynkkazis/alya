```kotlin
/**
 * Alya Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package app.riynkk.alya.ui.component

/**
 * The Alya "AL" monogram as vector outlines in a 1024 × 1024 box, split into
 * two independent parts along the diagonal slash so each part can move on its
 * own in [rymLoader] and [rymDownloadLoader].
 *
 * Traced from the AL logo PNG scaled to fit cleanly inside the view box:
 * [VIEW_LEFT], [VIEW_TOP], [VIEW_SIZE].
 */
internal object rymLogoShapes {
    const val VIEW_LEFT = 0f
    const val VIEW_TOP = 0f
    const val VIEW_SIZE = 1024f

    /** Left monogram piece ("A" with crossbar). */
    const val PART_A =
        "M513.6 224.5 L500.2 220.6 L430.1 220.6 L415.1 225.3 L403.3 237.9 L189.1 769.5 L182.0 790.8 " +
        "L185.2 800.3 L193.0 803.4 L256.8 803.4 L274.9 801.0 L281.2 797.1 L289.9 784.5 L334.8 669.5 " +
        "L342.7 660.9 L537.2 659.3 L544.3 653.8 L543.5 642.7 L520.7 586.0 L508.8 568.7 L493.1 566.3 " +
        "L384.4 566.3 L379.7 562.4 L388.3 535.6 L460.8 363.1 L463.2 361.6 L465.5 363.9 L507.3 462.4 " +
        "L512.0 465.5 L515.9 464.7 L571.9 365.5 L574.2 353.7 L570.3 335.6 L530.1 242.6 L523.8 232.4 Z"

    /** Right monogram piece (tilted "L"). */
    const val PART_L =
        "M593.1 419.1 L587.6 425.4 L539.6 526.2 L539.6 541.1 L647.5 785.3 L665.6 800.3 L685.3 803.4 " +
        "L810.5 803.4 L833.3 800.3 L838.8 795.5 L842.0 785.3 L842.0 717.6 L838.1 709.7 L819.9 703.4 " +
        "L731.7 703.4 L719.1 698.7 L712.8 692.4 L604.1 428.5 L598.6 419.9 Z"
}
```