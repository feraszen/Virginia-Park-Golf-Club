package ca.keyin.vipgolfclub.service;

import ca.keyin.vipgolfclub.dto.MemberDTO;
import ca.keyin.vipgolfclub.entity.*;
import ca.keyin.vipgolfclub.mapper.MemberMapper;
import ca.keyin.vipgolfclub.repository.MemberRepository;
import ca.keyin.vipgolfclub.exception.ResourceNotFoundException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

	@Mock
	MemberRepository repository;

	MemberService service;

	@BeforeEach
	void setup() {
		service = new MemberService(repository, new MemberMapper());
	}

	@Test
	void createNormalizesEmailAndUsesRepository() {
		MemberDTO dto = MemberDTO.builder()
			.memberName(" Alex ")
			.memberAddress(" Park ")
			.memberEmail(" ALEX@EXAMPLE.COM ")
			.memberPhoneNumber(" 7095550100 ")
			.membershipStartDate(LocalDate.of(2020, 1, 1))
			.membershipType(MembershipType.ANNUAL)
			.build();
		when(repository.saveAndFlush(any())).thenAnswer(inv -> {
			Member m = inv.getArgument(0);
			m.setId(1L);
			return m;
		});
		MemberDTO result = service.create(dto);
		assertEquals("alex@example.com", result.getMemberEmail());
		assertEquals("Alex", result.getMemberName());
		assertEquals(1L, result.getId());
	}

	@Test
	void missingMemberHasUsefulError() {
		when(repository.findById(42L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> service.get(42L));
		verify(repository).findById(42L);
	}

}
