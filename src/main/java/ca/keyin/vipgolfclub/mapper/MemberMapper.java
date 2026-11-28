package ca.keyin.vipgolfclub.mapper;

import ca.keyin.vipgolfclub.entity.*;
import ca.keyin.vipgolfclub.dto.MemberDTO;
import org.springframework.stereotype.Component;

@Component
public class MemberMapper {

	public MemberDTO toDto(Member entity) {
		return MemberDTO.builder()
			.id(entity.getId())
			.memberName(entity.getMemberName())
			.memberAddress(entity.getMemberAddress())
			.memberEmail(entity.getMemberEmail())
			.memberPhoneNumber(entity.getMemberPhoneNumber())
			.membershipStartDate(entity.getMembershipStartDate())
			.membershipType(entity.getMembershipType())
			.tournamentIds(entity.getTournaments().stream().map(Tournament::getId).sorted().toList())
			.build();
	}

	public void update(MemberDTO dto, Member entity) {
		entity.setMemberName(dto.getMemberName().trim());
		entity.setMemberAddress(dto.getMemberAddress().trim());
		entity.setMemberEmail(dto.getMemberEmail().trim().toLowerCase(java.util.Locale.ROOT));
		entity.setMemberPhoneNumber(dto.getMemberPhoneNumber().trim());
		entity.setMembershipStartDate(dto.getMembershipStartDate());
		entity.setMembershipType(dto.getMembershipType());
	}

}
