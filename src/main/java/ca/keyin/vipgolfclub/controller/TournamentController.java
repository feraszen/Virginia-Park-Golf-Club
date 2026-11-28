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

@RestController
@RequestMapping("/api/tournaments")
@RequiredArgsConstructor
public class TournamentController {

	private final TournamentService service;

	@GetMapping
	public List<TournamentDTO> all() {
		return service.all();
	}

	@GetMapping("/{id}")
	public TournamentDTO get(@PathVariable @Positive Long id) {
		return service.get(id);
	}

	@PostMapping
	public ResponseEntity<TournamentDTO> create(@Valid @RequestBody TournamentDTO dto) {
		TournamentDTO created = service.create(dto);
		return ResponseEntity.created(URI.create("/api/tournaments/" + created.getId())).body(created);
	}

	@PutMapping("/{id}")
	public TournamentDTO update(@PathVariable @Positive Long id, @Valid @RequestBody TournamentDTO dto) {
		return service.update(id, dto);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search/start-date")
	public List<TournamentDTO> byDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return service.byDate(date);
	}

	@GetMapping("/search/location")
	public List<TournamentDTO> byLocation(@RequestParam @NotBlank String location) {
		return service.byLocation(location);
	}

	@PostMapping("/{tournamentId}/members/{memberId}")
	public TournamentDTO register(@PathVariable @Positive Long tournamentId, @PathVariable @Positive Long memberId) {
		return service.register(tournamentId, memberId);
	}

}
