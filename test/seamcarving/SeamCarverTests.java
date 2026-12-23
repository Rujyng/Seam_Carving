package seamcarving;

import edu.princeton.cs.algs4.Picture;
import org.junit.jupiter.api.Test;
import seamcarving.SeamCarver.Seam;
import seamcarving.energy.EnergyFunction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static seamcarving.Utils.Orientation.HORIZONTAL;
import static seamcarving.Utils.Orientation.VERTICAL;

public class SeamCarverTests {

    private static SeamCarver carver(int width, int height, EnergyFunction energyFunction) {
        return new SeamCarver(new Picture(width, height), energyFunction, new DynamicProgrammingSeamFinder());
    }

    @Test
    public void findLowestEnergySeam_withCheapColumn_returnsVerticalSeam() {
        Seam seam = carver(5, 5, (p, x, y) -> x == 2 ? 1 : 9).findLowestEnergySeam();
        assertThat(seam.orientation()).isEqualTo(VERTICAL);
        assertThat(seam.path()).containsExactly(2, 2, 2, 2, 2);
    }

    @Test
    public void findLowestEnergySeam_withCheapRow_returnsHorizontalSeam() {
        Seam seam = carver(5, 5, (p, x, y) -> y == 2 ? 1 : 9).findLowestEnergySeam();
        assertThat(seam.orientation()).isEqualTo(HORIZONTAL);
        assertThat(seam.path()).containsExactly(2, 2, 2, 2, 2);
    }

    /** The horizontal seam has more energy in total (10 vs. 7), but less per pixel (1 vs. 1.75). */
    @Test
    public void findLowestEnergySeam_comparesAverageEnergy() {
        Seam seam = carver(10, 4, (p, x, y) -> y == 0 ? 1 : 2).findLowestEnergySeam();
        assertThat(seam.orientation()).isEqualTo(HORIZONTAL);
    }

    @Test
    public void removeLowestEnergySeam_shrinksOnlyTheChosenDirection() {
        SeamCarver carver = carver(6, 5, (p, x, y) -> y == 2 ? 1 : 9);
        carver.removeLowestEnergySeam();
        assertThat(carver.width()).isEqualTo(6);
        assertThat(carver.height()).isEqualTo(4);
    }

    @Test
    public void removeLowestEnergySeam_stopsAtMinimumSize() {
        SeamCarver carver = carver(4, 3, (p, x, y) -> y == 1 ? 1 : 9);
        carver.removeLowestEnergySeam(); // the height is already minimal, so the width must shrink
        assertThat(carver.width()).isEqualTo(3);
        assertThatThrownBy(carver::removeLowestEnergySeam).isInstanceOf(IllegalStateException.class);
    }
}
