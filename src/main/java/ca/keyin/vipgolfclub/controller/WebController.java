package ca.keyin.vipgolfclub.controller;

import ca.keyin.vipgolfclub.dto.*;
import ca.keyin.vipgolfclub.entity.MembershipType;
import ca.keyin.vipgolfclub.service.*;
import ca.keyin.vipgolfclub.exception.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;

@Controller
@RequiredArgsConstructor
public class WebController {

	private final MemberService members;

	private final TournamentService tournaments;

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("memberCount", members.all().size());
		model.addAttribute("tournamentCount", tournaments.all().size());
		return "home";
	}

	@GetMapping("/members")
	public String members(Model model) {
		model.addAttribute("member", new MemberDTO());
		return memberPage(model);
	}

	private String memberPage(Model model) {
		model.addAttribute("members", members.all());
		model.addAttribute("types", MembershipType.values());
		return "members";
	}

	@PostMapping("/members")
	public String addMember(@Valid @ModelAttribute("member") MemberDTO dto, BindingResult errors, Model model,
			RedirectAttributes flash) {
		if (errors.hasErrors())
			return memberPage(model);
		try {
			members.create(dto);
		}
		catch (DataIntegrityViolationException ex) {
			errors.rejectValue("memberEmail", "duplicate", "This email is already registered");
			return memberPage(model);
		}
		flash.addFlashAttribute("success", "Member added successfully");
		return "redirect:/members";
	}

	@GetMapping("/tournaments")
	public String tournaments(Model model) {
		model.addAttribute("tournament", new TournamentDTO());
		return tournamentPage(model);
	}

	private String tournamentPage(Model model) {
		model.addAttribute("tournaments", tournaments.all());
		return "tournaments";
	}

	@PostMapping("/tournaments")
	public String addTournament(@Valid @ModelAttribute("tournament") TournamentDTO dto, BindingResult errors,
			Model model, RedirectAttributes flash) {
		if (errors.hasErrors())
			return tournamentPage(model);
		tournaments.create(dto);
		flash.addFlashAttribute("success", "Tournament added successfully");
		return "redirect:/tournaments";
	}

	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("members", members.all());
		model.addAttribute("tournaments", tournaments.all());
		return "register";
	}

	@PostMapping("/register")
	public String registerMember(@RequestParam @Positive Long tournamentId, @RequestParam @Positive Long memberId,
			RedirectAttributes flash) {
		try {
			tournaments.register(tournamentId, memberId);
			flash.addFlashAttribute("success", "Member registered successfully");
		}
		catch (ConflictException | ResourceNotFoundException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/register";
	}

}
