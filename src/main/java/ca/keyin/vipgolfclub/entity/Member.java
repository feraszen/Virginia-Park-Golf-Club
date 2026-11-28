package ca.keyin.vipgolfclub.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "members")
@Getter
@Setter
public class Member {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String memberName;

	@Column(nullable = false, length = 255)
	private String memberAddress;

	@Column(nullable = false, unique = true, length = 254)
	private String memberEmail;

	@Column(nullable = false, length = 30)
	private String memberPhoneNumber;

	@Column(nullable = false)
	private LocalDate membershipStartDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MembershipType membershipType;

	@ManyToMany
	@JoinTable(name = "member_tournaments", joinColumns = @JoinColumn(name = "member_id"),
			inverseJoinColumns = @JoinColumn(name = "tournament_id"))
	private Set<Tournament> tournaments = new HashSet<>();

}
