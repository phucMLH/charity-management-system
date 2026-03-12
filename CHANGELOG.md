# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-01-16

### Added

- Initial release of Charity Management System Backend
- JWT authentication and authorization system
- User management with role-based access control (USER, ORGANIZER, ADMIN)
- Campaign management (CRUD operations)
- Donation tracking and management
- Beneficiary management system
- RESTful API with comprehensive endpoints
- Swagger/OpenAPI 3.0 documentation
- Pagination support for all list endpoints
- Exception handling with standardized error responses
- Docker support with multi-stage builds
- Docker Compose setup for full-stack deployment
- PostgreSQL database integration
- Unit and integration tests
- Security features:
  - BCrypt password encryption
  - JWT token-based authentication
  - CSRF protection
  - Input validation
  - SQL injection prevention
- Database auditing (createdAt, updatedAt)
- Health check endpoints
- Comprehensive README documentation
- API testing guide
- Troubleshooting guide

### Security

- JWT secret configuration
- Password encryption with BCrypt
- Role-based access control
- Secure HTTP headers
- Input validation for all endpoints

### Technical Stack

- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- PostgreSQL 16
- Docker & Docker Compose
- Swagger/OpenAPI 3.0
- JUnit 5 & Mockito
- Maven

### API Endpoints

#### Authentication

- POST `/api/auth/register` - User registration
- POST `/api/auth/login` - User login

#### Campaigns

- GET `/api/campaigns` - List all campaigns (with pagination)
- GET `/api/campaigns/{id}` - Get campaign details
- POST `/api/campaigns` - Create new campaign (ORGANIZER/ADMIN)
- PUT `/api/campaigns/{id}` - Update campaign (Owner/ADMIN)
- PATCH `/api/campaigns/{id}/status` - Update campaign status
- DELETE `/api/campaigns/{id}` - Delete campaign (Owner/ADMIN)
- GET `/api/campaigns/my-campaigns` - Get user's campaigns
- GET `/api/campaigns/status/{status}` - Filter by status

#### Donations

- POST `/api/donations/campaigns/{campaignId}` - Create donation
- GET `/api/donations/{id}` - Get donation details
- GET `/api/donations/campaigns/{campaignId}` - List campaign donations
- GET `/api/donations/my-donations` - Get user's donations

## [Unreleased]

### Planned Features

- Email notifications for donations
- Payment gateway integration (VNPay, Momo, PayPal)
- Campaign categories and tags
- Search functionality
- File upload for campaign images
- Campaign reports and analytics
- Admin dashboard APIs
- Two-factor authentication
- Rate limiting
- Caching with Redis
- Message queue integration
- Real-time notifications with WebSocket
- Export data to CSV/Excel
- Multi-language support
- Social media integration

### Future Improvements

- Performance optimization
- Enhanced security measures
- Advanced search with Elasticsearch
- GraphQL API support
- Microservices architecture
- Kubernetes deployment configuration
- CI/CD pipeline setup
- Monitoring and alerting (Prometheus, Grafana)
- API rate limiting
- Request/Response logging
- Audit trail for sensitive operations

---

For more details about upcoming features, check the project roadmap or GitHub issues.
