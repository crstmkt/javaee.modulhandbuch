package de.javaee.modulhandbuch.backend.studiengang;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StudiengangRepository extends JpaRepository<Studiengang, Long>, JpaSpecificationExecutor<Studiengang> {
}
