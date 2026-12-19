package de.javaee.modulhandbuch.backend.literatur;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LiteraturRepository extends JpaRepository<Literatur, Long>, JpaSpecificationExecutor<Literatur> {
}
