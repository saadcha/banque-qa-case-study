package com.banquefictive;
import org.springframework.data.jpa.repository.JpaRepository;
interface AuditRepository extends JpaRepository<AuditEvent,Long> {}
