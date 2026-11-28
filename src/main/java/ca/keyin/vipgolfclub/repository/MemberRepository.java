package ca.keyin.vipgolfclub.repository;

import ca.keyin.vipgolfclub.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

	List<Member> findByMemberNameContainingIgnoreCaseOrderByIdAsc(String name);

	List<Member> findByMembershipTypeOrderByIdAsc(MembershipType type);

	List<Member> findByMemberPhoneNumberContainingOrderByIdAsc(String phone);

	@Query("select distinct m from Member m join m.tournaments t where t.startDate = :date order by m.id")
	List<Member> findByTournamentStartDate(@Param("date") LocalDate date);

}
