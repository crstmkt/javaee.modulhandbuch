package de.javaee.modulhandbuch.backend.zuordnung;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface ModulzuordnungRepository
        extends JpaRepository<Modulzuordnung, Long>, JpaSpecificationExecutor<Modulzuordnung> {

    boolean existsByHandbuchIdAndModulIdAndIdNot(Long handbuchId, Long modulId, Long id);

    long countByHandbuchIdAndStudiensemesterAndIdNot(Long handbuchId, int studiensemester, Long id);

    List<Modulzuordnung> findByHandbuchIdAndStudiensemesterOrderByPositionAscIdAsc(Long handbuchId, int studiensemester);

    List<Modulzuordnung> findByHandbuchIdOrderByStudiensemesterAscPositionAscIdAsc(Long handbuchId);

    boolean existsByHandbuchId(Long handbuchId);

    boolean existsByModulId(Long modulId);

    /** Höchstes belegtes Semester eines Handbuchs. */
    @Query("select max(z.studiensemester) from Modulzuordnung z where z.handbuch.id = ?1")
    Optional<Integer> hoechstesBelegtesSemester(Long handbuchId);

    /** Größte Anzahl an Zuordnungen in einem Semester des Handbuchs. */
    @Query("select count(z) from Modulzuordnung z where z.handbuch.id = ?1 group by z.studiensemester order by count(z) desc")
    List<Long> belegungJeSemesterAbsteigend(Long handbuchId);
}
