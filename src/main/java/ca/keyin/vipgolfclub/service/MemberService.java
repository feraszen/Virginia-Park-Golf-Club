package ca.keyin.vipgolfclub.service;

import ca.keyin.vipgolfclub.dto.MemberDTO;
import ca.keyin.vipgolfclub.entity.*;
import ca.keyin.vipgolfclub.mapper.MemberMapper;
import ca.keyin.vipgolfclub.repository.MemberRepository;
import ca.keyin.vipgolfclub.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

	private final MemberRepository repository;

	private final MemberMapper mapper;

	public List<MemberDTO> all() {
		return repository.findAll(Sort.by("id")).stream().map(mapper::toDto).toList();
	}

	public MemberDTO get(Long id) {
		return mapper.toDto(require(id));
	}

	public Member require(Long id) {
		return repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Member " + id + " was not found"));
	}

	@Transactional
	public MemberDTO create(MemberDTO dto) {
		Member member = new Member();
		mapper.update(dto, member);
		return mapper.toDto(repository.saveAndFlush(member));
	}

	@Transactional
	public MemberDTO update(Long id, MemberDTO dto) {
		Member member = require(id);
		mapper.update(dto, member);
		return mapper.toDto(repository.saveAndFlush(member));
	}

	@Transactional
	public void delete(Long id) {
		Member member = require(id);
		member.getTournaments().forEach(t -> t.getMembers().remove(member));
		member.getTournaments().clear();
		repository.delete(member);
	}

	public List<MemberDTO> byName(String name) {
		return repository.findByMemberNameContainingIgnoreCaseOrderByIdAsc(name.trim())
			.stream()
			.map(mapper::toDto)
			.toList();
	}

	public List<MemberDTO> byType(MembershipType type) {
		return repository.findByMembershipTypeOrderByIdAsc(type).stream().map(mapper::toDto).toList();
	}

	public List<MemberDTO> byPhone(String phone) {
		return repository.findByMemberPhoneNumberContainingOrderByIdAsc(phone.trim())
			.stream()
			.map(mapper::toDto)
			.toList();
	}

	public List<MemberDTO> byTournamentDate(LocalDate date) {
		return repository.findByTournamentStartDate(date).stream().map(mapper::toDto).toList();
	}

}
