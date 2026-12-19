package de.javaee.modulhandbuch.backend.handbuch;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ModulhandbuchRepository
        extends JpaRepository<Modulhandbuch, Long>, JpaSpecificationExecutor<Modulhandbuch> {

    boolean existsByStudiengangIdAndVersion(Long studiengangId, String version);

    boolean existsByStudiengangIdAndVersionAndIdNot(Long studiengangId, String version, Long id);

    boolean existsByStudiengangId(Long studiengangId);
}
