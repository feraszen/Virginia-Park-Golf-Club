package ca.keyin.vipgolfclub.service;

import ca.keyin.vipgolfclub.dto.TournamentDTO;
import ca.keyin.vipgolfclub.entity.*;
import ca.keyin.vipgolfclub.mapper.TournamentMapper;
import ca.keyin.vipgolfclub.repository.TournamentRepository;
import ca.keyin.vipgolfclub.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TournamentService {

	private final TournamentRepository repository;

	private final TournamentMapper mapper;

	private final MemberService members;

	public List<TournamentDTO> all() {
		return repository.findAll(Sort.by("id")).stream().map(mapper::toDto).toList();
	}

	public TournamentDTO get(Long id) {
		return mapper.toDto(require(id));
	}

	public Tournament require(Long id) {
		return repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Tournament " + id + " was not found"));
	}

	@Transactional
	public TournamentDTO create(TournamentDTO dto) {
		checkDates(dto);
		Tournament tournament = new Tournament();
		mapper.update(dto, tournament);
		return mapper.toDto(repository.saveAndFlush(tournament));
	}

	@Transactional
	public TournamentDTO update(Long id, TournamentDTO dto) {
		checkDates(dto);
		Tournament tournament = require(id);
		mapper.update(dto, tournament);
		return mapper.toDto(repository.saveAndFlush(tournament));
	}

	private void checkDates(TournamentDTO dto) {
		if (!dto.isDateRangeValid())
			throw new IllegalArgumentException("End date must be on or after start date");
	}

	@Transactional
	public void delete(Long id) {
		Tournament tournament = require(id);
		tournament.getMembers().forEach(m -> m.getTournaments().remove(tournament));
		tournament.getMembers().clear();
		repository.delete(tournament);
	}

	@Transactional
	public TournamentDTO register(Long tournamentId, Long memberId) {
		Tournament tournament = repository.findForRegistration(tournamentId)
			.orElseThrow(() -> new ResourceNotFoundException("Tournament " + tournamentId + " was not found"));
		Member member = members.require(memberId);
		if (!member.getTournaments().add(tournament))
			throw new ConflictException("Member is already registered in this tournament");
		tournament.getMembers().add(member);
		return mapper.toDto(tournament);
	}

	public List<TournamentDTO> byDate(LocalDate date) {
		return repository.findByStartDateOrderByIdAsc(date).stream().map(mapper::toDto).toList();
	}

	public List<TournamentDTO> byLocation(String location) {
		return repository.findByLocationContainingIgnoreCaseOrderByIdAsc(location.trim())
			.stream()
			.map(mapper::toDto)
			.toList();
	}

}
