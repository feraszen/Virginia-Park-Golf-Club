# Postman evidence

These are actual request/response captures from the student's manual demonstrations. Some captures show the earlier local database and others show the RDS demonstration; they are not a single collection-run report.

| Required feature | Evidence |
| --- | --- |
| Add member | [201 Created](create-member.png) |
| Retrieve members | [200 OK](get-members.png) |
| Add tournament | [201 Created](create-tournament.png) |
| Retrieve tournaments | [200 OK](get-tournaments.png) |
| Register member | [200 OK with member ID](register-member.png) |
| Search members by name | [200 OK with Alex results](search-member-name.png) |
| Search members by membership type | [200 OK with ANNUAL results](search-membership-type.png) |
| Search members by phone | [200 OK with phone substring results](search-member-phone.png) |
| Search members by tournament start date | [200 OK with registered member](search-members-tournament-date.png) |
| Search tournaments by start date | [200 OK with tournament](search-tournaments-start-date.png) |
| Search tournaments by location | [200 OK with matching RDS Golf Course](search-tournaments-location.png) |

All six search endpoints exist and were exercised earlier in Swagger and automated tests. All eleven required categories have reviewed captures with successful data results. The location screenshot uses `location=RDS` and shows the matching RDS Golf Course tournament.
