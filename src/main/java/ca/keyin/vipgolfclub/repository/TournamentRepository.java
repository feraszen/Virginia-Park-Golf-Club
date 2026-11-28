package ca.keyin.vipgolfclub.repository;

import ca.keyin.vipgolfclub.entity.Tournament;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.*;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {

	List<Tournament> findByStartDateOrderByIdAsc(LocalDate date);

	List<Tournament> findByLocationContainingIgnoreCaseOrderByIdAsc(String location);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select t from Tournament t where t.id = :id")
	Optional<Tournament> findForRegistration(@Param("id") Long id);

}
