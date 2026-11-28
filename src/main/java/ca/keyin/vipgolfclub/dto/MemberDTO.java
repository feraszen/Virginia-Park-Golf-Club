package ca.keyin.vipgolfclub.dto;

import ca.keyin.vipgolfclub.entity.MembershipType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDTO {

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Long id;

	@NotBlank
	@Size(max = 100)
	private String memberName;

	@NotBlank
	@Size(max = 255)
	private String memberAddress;

	@NotBlank
	@Email
	@Size(max = 254)
	private String memberEmail;

	@NotBlank
	@Pattern(regexp = "[+0-9() .-]{7,30}", message = "Phone must contain 7 to 30 valid phone characters")
	private String memberPhoneNumber;

	@NotNull
	@PastOrPresent
	private LocalDate membershipStartDate;

	@NotNull
	private MembershipType membershipType;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private List<Long> tournamentIds;

}
