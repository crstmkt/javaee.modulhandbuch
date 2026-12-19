package de.javaee.modulhandbuch.backend.modul;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ModulRepository extends JpaRepository<Modul, Long>, JpaSpecificationExecutor<Modul> {

    boolean existsByTitel(String titel);

    boolean existsByTitelAndIdNot(String titel, Long id);

    boolean existsByKennnummer(String kennnummer);

    boolean existsByKennnummerAndIdNot(String kennnummer, Long id);

    boolean existsByModulbeauftragterId(Long dozentId);

    boolean existsByLehrendeId(Long dozentId);

    boolean existsByLiteraturId(Long literaturId);
}
