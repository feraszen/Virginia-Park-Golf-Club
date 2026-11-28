package ca.keyin.vipgolfclub.controller;

import ca.keyin.vipgolfclub.dto.*;
import ca.keyin.vipgolfclub.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.net.URI;
import java.util.List;
import ca.keyin.vipgolfclub.entity.MembershipType;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

	private final MemberService service;

	@GetMapping
	public List<MemberDTO> all() {
		return service.all();
	}

	@GetMapping("/{id}")
	public MemberDTO get(@PathVariable @Positive Long id) {
		return service.get(id);
	}

	@PostMapping
	public ResponseEntity<MemberDTO> create(@Valid @RequestBody MemberDTO dto) {
		MemberDTO created = service.create(dto);
		return ResponseEntity.created(URI.create("/api/members/" + created.getId())).body(created);
	}

	@PutMapping("/{id}")
	public MemberDTO update(@PathVariable @Positive Long id, @Valid @RequestBody MemberDTO dto) {
		return service.update(id, dto);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search/name")
	public List<MemberDTO> byName(@RequestParam @NotBlank String name) {
		return service.byName(name);
	}

	@GetMapping("/search/membership-type")
	public List<MemberDTO> byType(@RequestParam MembershipType type) {
		return service.byType(type);
	}

	@GetMapping("/search/phone")
	public List<MemberDTO> byPhone(@RequestParam @NotBlank String phone) {
		return service.byPhone(phone);
	}

	@GetMapping("/search/tournament-start-date")
	public List<MemberDTO> byDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return service.byTournamentDate(date);
	}

}
