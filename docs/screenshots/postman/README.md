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
| Search tournaments by location | [200 OK but empty result for Virginia](search-tournaments-location.png); replace with a matching RDS search |

All six search endpoints exist and were exercised earlier in Swagger and automated tests. All eleven categories now have captures. Ten show successful data results; the location capture shows an empty array for `Virginia`. Replace it with `location=RDS` and a non-empty result to demonstrate matching location search.
