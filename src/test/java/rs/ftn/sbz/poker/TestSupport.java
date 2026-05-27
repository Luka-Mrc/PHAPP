package rs.ftn.sbz.poker;

import org.kie.api.runtime.KieSession;

import java.util.ArrayList;
import java.util.List;

/** Pomocne metode za citanje cinjenica iz radne memorije u testovima. */
final class TestSupport {

    private TestSupport() {
    }

    @SuppressWarnings("unchecked")
    static <T> List<T> facts(KieSession session, Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Object o : session.getObjects(type::isInstance)) {
            result.add((T) o);
        }
        return result;
    }

    static <T> T first(KieSession session, Class<T> type) {
        List<T> all = facts(session, type);
        if (all.isEmpty()) {
            throw new AssertionError("Nije pronadjena cinjenica tipa " + type.getSimpleName());
        }
        return all.get(0);
    }

    static <T> boolean exists(KieSession session, Class<T> type) {
        return !facts(session, type).isEmpty();
    }
}
