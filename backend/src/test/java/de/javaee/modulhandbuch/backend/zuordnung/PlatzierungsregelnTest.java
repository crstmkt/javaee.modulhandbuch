package de.javaee.modulhandbuch.backend.zuordnung;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Jede Platzierungsregel einzeln (FA-04, FA-10). */
class PlatzierungsregelnTest {

    static final long HANDBUCH = 10L;
    static final long MODUL = 20L;

    ModulzuordnungRepository repository;
    Modulhandbuch handbuch;

    @BeforeEach
    void setUp() {
        repository = mock(ModulzuordnungRepository.class);
        handbuch = new Modulhandbuch();
        ReflectionTestUtils.setField(handbuch, "id", HANDBUCH);
        handbuch.setAnzahlSemester(6);
        handbuch.setMaxModuleProSemester(2);
    }

    static Platzierung neu(int semester) {
        return new Platzierung(null, MODUL, semester);
    }

    @Nested
    class SemesterImBereich {

        final Platzierungsregel regel = new SemesterImBereichRegel();

        @Test
        void ersteUndLetztesSemesterSindErlaubt() {
            assertThatCode(() -> regel.pruefe(handbuch, neu(1))).doesNotThrowAnyException();
            assertThatCode(() -> regel.pruefe(handbuch, neu(6))).doesNotThrowAnyException();
        }

        @Test
        void semesterAusserhalbDesHandbuchs() {
            assertThatThrownBy(() -> regel.pruefe(handbuch, neu(7)))
                    .isInstanceOf(KonfliktException.class)
                    .hasMessageContaining("Semester 7");
            assertThatThrownBy(() -> regel.pruefe(handbuch, neu(0))).isInstanceOf(KonfliktException.class);
        }
    }

    @Nested
    class ModulNurEinmal {

        Platzierungsregel regel;

        @BeforeEach
        void setUp() {
            regel = new ModulNurEinmalRegel(repository);
        }

        @Test
        void modulNochNichtImHandbuch() {
            when(repository.existsByHandbuchIdAndModulIdAndIdNot(HANDBUCH, MODUL, Platzierung.KEINE_ID)).thenReturn(false);
            assertThatCode(() -> regel.pruefe(handbuch, neu(1))).doesNotThrowAnyException();
        }

        @Test
        void modulBereitsImHandbuch() {
            when(repository.existsByHandbuchIdAndModulIdAndIdNot(HANDBUCH, MODUL, Platzierung.KEINE_ID)).thenReturn(true);
            assertThatThrownBy(() -> regel.pruefe(handbuch, neu(1)))
                    .isInstanceOf(KonfliktException.class)
                    .hasMessageContaining("bereits");
        }

        @Test
        void eigeneZuordnungZaehltBeimVerschiebenNicht() {
            when(repository.existsByHandbuchIdAndModulIdAndIdNot(HANDBUCH, MODUL, 5L)).thenReturn(false);
            assertThatCode(() -> regel.pruefe(handbuch, new Platzierung(5L, MODUL, 2))).doesNotThrowAnyException();
        }
    }

    @Nested
    class MaxModuleProSemester {

        Platzierungsregel regel;

        @BeforeEach
        void setUp() {
            regel = new MaxModuleProSemesterRegel(repository);
        }

        @Test
        void unterDemMaximum() {
            when(repository.countByHandbuchIdAndStudiensemesterAndIdNot(HANDBUCH, 3, Platzierung.KEINE_ID)).thenReturn(1L);
            assertThatCode(() -> regel.pruefe(handbuch, neu(3))).doesNotThrowAnyException();
        }

        @Test
        void semesterIstVoll() {
            when(repository.countByHandbuchIdAndStudiensemesterAndIdNot(HANDBUCH, 3, Platzierung.KEINE_ID)).thenReturn(2L);
            assertThatThrownBy(() -> regel.pruefe(handbuch, neu(3)))
                    .isInstanceOf(KonfliktException.class)
                    .hasMessage("In Semester 3 sind höchstens 2 Module erlaubt.");
        }

        @Test
        void umsortierenImVollenSemesterIstErlaubt() {
            // die verschobene Zuordnung selbst wird nicht mitgezählt
            when(repository.countByHandbuchIdAndStudiensemesterAndIdNot(eq(HANDBUCH), anyInt(), anyLong())).thenReturn(1L);
            assertThatCode(() -> regel.pruefe(handbuch, new Platzierung(5L, MODUL, 3))).doesNotThrowAnyException();
        }
    }
}
