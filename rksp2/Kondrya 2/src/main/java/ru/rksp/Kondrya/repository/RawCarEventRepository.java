package ru.rksp.Kondrya.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rksp.Kondrya.model.RawCarEvent;

@Repository
public interface RawCarEventRepository extends JpaRepository<RawCarEvent, Long> {
}
