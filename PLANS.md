# PLANS.md

- [x] Expose the accessible personal channel to the Advanced Chat legend.
- [x] Give a consent-specific hint for blocked intercom shortcuts.
- [ ] Verify the hint with a declined player on Development.

Planning is stored in repository-local docs.

- Active implementation tasks: [docs/active/](docs/active/)
- Roadmaps and larger plans: [docs/roadmaps/](docs/roadmaps/)
- Completed phase summaries: [docs/phase-archive.md](docs/phase-archive.md)
- Planning and documentation standards: [docs/policies/repository-policy.md](docs/policies/repository-policy.md)

Every implementation plan must include objective, ownership, dependencies, risks, validation strategy, affected repositories/plugins, rollback considerations, and a markdown checkbox checklist.

## Maintenance

Incoming relay frames are decoded once before dispatch.
