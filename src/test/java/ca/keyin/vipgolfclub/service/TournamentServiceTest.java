package ca.keyin.vipgolfclub.service;

import ca.keyin.vipgolfclub.dto.TournamentDTO;
import ca.keyin.vipgolfclub.entity.*;
import ca.keyin.vipgolfclub.mapper.TournamentMapper;
import ca.keyin.vipgolfclub.repository.TournamentRepository;
import ca.keyin.vipgolfclub.exception.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TournamentServiceTest {

	@Mock
	TournamentRepository repository;

	@Mock
	MemberService members;

	TournamentService service;

	@BeforeEach
	void setup() {
		service = new TournamentService(repository, new TournamentMapper(), members);
	}

	@Test
	void rejectsReversedDatesBeforeSaving() {
		TournamentDTO dto = TournamentDTO.builder()
			.startDate(LocalDate.of(2027, 6, 2))
			.endDate(LocalDate.of(2027, 6, 1))
			.build();
		assertThrows(IllegalArgumentException.class, () -> service.create(dto));
		verifyNoInteractions(repository);
	}

	@Test
	void registrationUpdatesBothSidesAndRejectsDuplicate() {
		Member m = new Member();
		m.setId(1L);
		Tournament t = new Tournament();
		t.setId(2L);
		when(repository.findForRegistration(2L)).thenReturn(Optional.of(t));
		when(members.require(1L)).thenReturn(m);
		assertEquals(1L, service.register(2L, 1L).getMemberIds().getFirst());
		assertTrue(m.getTournaments().contains(t));
		assertThrows(ConflictException.class, () -> service.register(2L, 1L));
	}

	@Test
	void missingTournamentStopsRegistration() {
		when(repository.findForRegistration(2L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> service.register(2L, 1L));
		verifyNoInteractions(members);
	}

}
