# Three-member collaboration

## Suggested responsibilities
- Member 1: `frontend-movies` branch — Home, movie list, movie details and search.
- Member 2: `frontend-booking` branch — Login, registration, seat selection, booking history.
- Member 3: `backend-api` branch — Spring Boot APIs, PostgreSQL, data seeding, integration.

## Branch workflow
```bash
git clone <repository-url>
git checkout -b your-feature-branch
# make changes
git add .
git commit -m "Describe your change"
git push -u origin your-feature-branch
```
Open a Pull Request to `main`. Review and test before merging.

## Integration contract
- Backend base URL: `http://localhost:8080/api`
- Frontend Vite URL: `http://localhost:5173`
- Agree before changing endpoint paths or JSON fields.
- Frontend can use mock data while backend endpoints are being implemented.
