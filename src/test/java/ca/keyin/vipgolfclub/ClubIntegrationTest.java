package ca.keyin.vipgolfclub;

import ca.keyin.vipgolfclub.repository.*;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClubIntegrationTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	ObjectMapper json;

	@Autowired
	MemberRepository members;

	@Autowired
	TournamentRepository tournaments;
	static final String MEMBER = """
			{"memberName":"Alex Green","memberAddress":"12 Park Road","memberEmail":"alex@example.com","memberPhoneNumber":"709-555-0100","membershipStartDate":"2020-01-01","membershipType":"ANNUAL"}
			""";
	static final String TOURNAMENT = """
			{"startDate":"2027-06-01","endDate":"2027-06-02","location":"Virginia Park","entryFee":50.00,"cashPrizeAmount":1000.00}
			""";

	@BeforeEach
	void clean() {
		members.deleteAll();
		tournaments.deleteAll();
	}

	long create(String resource, String body) throws Exception {
		String content = mvc.perform(post("/api/" + resource).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isCreated())
			.andExpect(header().exists("Location"))
			.andReturn()
			.getResponse()
			.getContentAsString();
		return json.readTree(content).get("id").asLong();
	}

	@Test
	void crudRegistrationAndEverySearch() throws Exception {
		long m = create("members", MEMBER), t = create("tournaments", TOURNAMENT);
		mvc.perform(get("/api/members")).andExpect(jsonPath("$[0].memberName").value("Alex Green"));
		mvc.perform(get("/api/tournaments")).andExpect(jsonPath("$[0].location").value("Virginia Park"));
		mvc.perform(get("/api/members/" + m)).andExpect(status().isOk());
		mvc.perform(get("/api/tournaments/" + t)).andExpect(status().isOk());
		mvc.perform(put("/api/members/" + m).contentType(MediaType.APPLICATION_JSON)
			.content(MEMBER.replace("Alex Green", "Alex Updated")))
			.andExpect(jsonPath("$.memberName").value("Alex Updated"));
		mvc.perform(put("/api/tournaments/" + t).contentType(MediaType.APPLICATION_JSON).content(TOURNAMENT))
			.andExpect(status().isOk());
		String registration = "/api/tournaments/" + t + "/members/" + m;
		mvc.perform(post(registration)).andExpect(status().isOk()).andExpect(jsonPath("$.memberIds[0]").value(m));
		mvc.perform(post(registration)).andExpect(status().isConflict());
		mvc.perform(get("/api/members/" + m)).andExpect(jsonPath("$.tournamentIds[0]").value(t));
		for (String query : new String[] { "members/search/name?name=alex",
				"members/search/membership-type?type=ANNUAL", "members/search/phone?phone=709",
				"members/search/tournament-start-date?date=2027-06-01", "tournaments/search/start-date?date=2027-06-01",
				"tournaments/search/location?location=virginia" })
			mvc.perform(get("/api/" + query)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
		mvc.perform(delete("/api/tournaments/" + t)).andExpect(status().isNoContent());
		mvc.perform(get("/api/members/" + m)).andExpect(jsonPath("$.tournamentIds").isEmpty());
		t = create("tournaments", TOURNAMENT);
		mvc.perform(post("/api/tournaments/" + t + "/members/" + m)).andExpect(status().isOk());
		mvc.perform(delete("/api/members/" + m)).andExpect(status().isNoContent());
		mvc.perform(get("/api/tournaments/" + t)).andExpect(jsonPath("$.memberIds").isEmpty());
	}

	@Test
	void invalidRequestsAndMissingResources() throws Exception {
		mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content("{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.memberName").exists());
		mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON)
			.content(MEMBER.replace("alex@example.com", "bad-email"))).andExpect(status().isBadRequest());
		mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON)
			.content(MEMBER.replace("2020-01-01", "2999-01-01"))).andExpect(status().isBadRequest());
		mvc.perform(post("/api/tournaments").contentType(MediaType.APPLICATION_JSON)
			.content(TOURNAMENT.replace("2027-06-02", "2027-05-01"))).andExpect(status().isBadRequest());
		mvc.perform(post("/api/tournaments").contentType(MediaType.APPLICATION_JSON)
			.content(TOURNAMENT.replace("50.00", "-1"))).andExpect(status().isBadRequest());
		mvc.perform(post("/api/tournaments").contentType(MediaType.APPLICATION_JSON)
			.content(TOURNAMENT.replace("50.00", "1.234"))).andExpect(status().isBadRequest());
		for (String resource : new String[] { "members", "tournaments" }) {
			mvc.perform(get("/api/" + resource + "/99999")).andExpect(status().isNotFound());
			mvc.perform(delete("/api/" + resource + "/99999")).andExpect(status().isNotFound());
			mvc.perform(put("/api/" + resource + "/99999").contentType(MediaType.APPLICATION_JSON)
				.content(resource.equals("members") ? MEMBER : TOURNAMENT)).andExpect(status().isNotFound());
		}
		mvc.perform(get("/api/members/search/membership-type?type=INVALID")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/members/search/name")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/members/search/name?name= ")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/members/0")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/tournaments/search/start-date?date=bad")).andExpect(status().isBadRequest());
		mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content("{"))
			.andExpect(status().isBadRequest());
		mvc.perform(post("/api/tournaments/99999/members/99999")).andExpect(status().isNotFound());
		long t = create("tournaments", TOURNAMENT);
		mvc.perform(post("/api/tournaments/" + t + "/members/99999")).andExpect(status().isNotFound());
		create("members", MEMBER);
		mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(MEMBER))
			.andExpect(status().isConflict());
		mvc.perform(get("/api/members/search/name?name=nobody")).andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void uiFormsAndSwagger() throws Exception {
		for (String page : new String[] { "/", "/members", "/tournaments", "/register" })
			mvc.perform(get(page)).andExpect(status().isOk());
		mvc.perform(post("/members").param("memberName", ""))
			.andExpect(status().isOk())
			.andExpect(view().name("members"));
		mvc.perform(post("/tournaments").param("location", ""))
			.andExpect(status().isOk())
			.andExpect(view().name("tournaments"));
		formMember("ui@example.com").andExpect(status().is3xxRedirection());
		formMember("ui@example.com").andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("member", "memberEmail"));
		mvc.perform(post("/tournaments").param("location", "Park")
			.param("startDate", "2027-06-01")
			.param("endDate", "2027-06-02")
			.param("entryFee", "10")
			.param("cashPrizeAmount", "100")).andExpect(status().is3xxRedirection());
		long m = members.findAll().getFirst().getId(), t = tournaments.findAll().getFirst().getId();
		mvc.perform(get("/members")).andExpect(status().isOk());
		mvc.perform(get("/tournaments")).andExpect(status().isOk());
		mvc.perform(get("/register")).andExpect(status().isOk());
		mvc.perform(get("/")).andExpect(status().isOk());
		mvc.perform(post("/register").param("memberId", "" + m).param("tournamentId", "" + t))
			.andExpect(flash().attributeExists("success"));
		mvc.perform(post("/register").param("memberId", "" + m).param("tournamentId", "" + t))
			.andExpect(flash().attributeExists("error"));
		mvc.perform(post("/register").param("memberId", "99999").param("tournamentId", "" + t))
			.andExpect(flash().attributeExists("error"));
		mvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.info.title").value("VIP Golf Club API"));
		mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

	ResultActions formMember(String email) throws Exception {
		return mvc.perform(post("/members").param("memberName", "UI Member")
			.param("memberAddress", "Park Road")
			.param("memberEmail", email)
			.param("memberPhoneNumber", "7095550100")
			.param("membershipStartDate", "2020-01-01")
			.param("membershipType", "MONTHLY"));
	}

}
