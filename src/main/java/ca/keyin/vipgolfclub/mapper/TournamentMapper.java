package ca.keyin.vipgolfclub.mapper;

import ca.keyin.vipgolfclub.entity.*;
import ca.keyin.vipgolfclub.dto.TournamentDTO;
import org.springframework.stereotype.Component;

@Component
public class TournamentMapper {

	public TournamentDTO toDto(Tournament entity) {
		return TournamentDTO.builder()
			.id(entity.getId())
			.startDate(entity.getStartDate())
			.endDate(entity.getEndDate())
			.location(entity.getLocation())
			.entryFee(entity.getEntryFee())
			.cashPrizeAmount(entity.getCashPrizeAmount())
			.memberIds(entity.getMembers().stream().map(Member::getId).sorted().toList())
			.build();
	}

	public void update(TournamentDTO dto, Tournament entity) {
		entity.setStartDate(dto.getStartDate());
		entity.setEndDate(dto.getEndDate());
		entity.setLocation(dto.getLocation().trim());
		entity.setEntryFee(dto.getEntryFee());
		entity.setCashPrizeAmount(dto.getCashPrizeAmount());
	}

}
