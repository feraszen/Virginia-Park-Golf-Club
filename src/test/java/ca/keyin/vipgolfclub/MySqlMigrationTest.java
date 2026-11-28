package ca.keyin.vipgolfclub;

import ca.keyin.vipgolfclub.dto.*;
import ca.keyin.vipgolfclub.entity.MembershipType;
import ca.keyin.vipgolfclub.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "MYSQL_TEST_URL", matches = ".+")
@SpringBootTest(properties = { "spring.datasource.url=${MYSQL_TEST_URL}",
		"spring.datasource.username=${MYSQL_TEST_USERNAME}", "spring.datasource.password=${MYSQL_TEST_PASSWORD}",
		"spring.jpa.hibernate.ddl-auto=validate", "spring.flyway.enabled=true" })
@ActiveProfiles("mysql-test")
@Transactional
class MySqlMigrationTest {

	@Autowired
	MemberService members;

	@Autowired
	TournamentService tournaments;

	@Test
	void migrationsMappingsAndRegistrationWorkOnMySql() {
		MemberDTO member = members.create(MemberDTO.builder()
			.memberName("Migration check")
			.memberAddress("Park Road")
			.memberEmail(UUID.randomUUID() + "@example.com")
			.memberPhoneNumber("7095550100")
			.membershipStartDate(LocalDate.of(2020, 1, 1))
			.membershipType(MembershipType.ANNUAL)
			.build());
		TournamentDTO tournament = tournaments.create(TournamentDTO.builder()
			.location("Migration check")
			.startDate(LocalDate.of(2027, 6, 1))
			.endDate(LocalDate.of(2027, 6, 2))
			.entryFee(BigDecimal.TEN)
			.cashPrizeAmount(BigDecimal.ZERO)
			.build());
		tournaments.register(tournament.getId(), member.getId());
		assertTrue(members.get(member.getId()).getTournamentIds().contains(tournament.getId()));
		tournaments.delete(tournament.getId());
		assertTrue(members.get(member.getId()).getTournamentIds().isEmpty());
	}

}
