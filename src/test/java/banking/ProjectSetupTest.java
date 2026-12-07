package banking;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectSetupTest {

    @Test
    void runsOnJava17OrNewer() {
        assertTrue(Runtime.version().feature() >= 17);
    }
}