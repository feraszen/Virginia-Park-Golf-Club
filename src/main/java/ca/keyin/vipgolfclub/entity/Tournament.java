package ca.keyin.vipgolfclub.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tournaments")
@Getter
@Setter
public class Tournament {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate startDate;

	@Column(nullable = false)
	private LocalDate endDate;

	@Column(nullable = false, length = 150)
	private String location;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal entryFee;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal cashPrizeAmount;

	@ManyToMany(mappedBy = "tournaments")
	private Set<Member> members = new HashSet<>();

}
