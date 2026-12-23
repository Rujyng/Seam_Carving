package seamcarving;

public class BasicDijkstraSeamFinderTests extends BasicSeamFinderTests {

    protected SeamFinder createSeamFinder() {
        return new DijkstraSeamFinder();
    }
}
