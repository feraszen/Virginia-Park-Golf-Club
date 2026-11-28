package ca.keyin.vipgolfclub.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TournamentDTO {

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Long id;

	@NotNull
	private LocalDate startDate;

	@NotNull
	private LocalDate endDate;

	@NotBlank
	@Size(max = 150)
	private String location;

	@NotNull
	@DecimalMin("0.00")
	@Digits(integer = 10, fraction = 2)
	private BigDecimal entryFee;

	@NotNull
	@DecimalMin("0.00")
	@Digits(integer = 10, fraction = 2)
	private BigDecimal cashPrizeAmount;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private List<Long> memberIds;

	@JsonIgnore
	@AssertTrue(message = "End date must be on or after start date")
	public boolean isDateRangeValid() {
		return startDate == null || endDate == null || !endDate.isBefore(startDate);
	}

}
