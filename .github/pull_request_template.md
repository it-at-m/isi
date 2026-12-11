# Pull Request

<!-- Links -->
[create-issue-link]: https://github.com/it-at-m/isi/issues/new/choose
[create-documentation-issue-link]: https://github.com/it-at-m/isi/issues/new?template=4-documentation-change.yml

## Changes

- ...
- ...

## Reference

Issue: #XXX

## Checklist

**Note**: If some checklist items are not relevant for your PR, just remove them.

### General

- [ ] ~~I have read the Contribution Guidelines (TBD)~~
- [ ] Met all acceptance criteria of the issue
- [ ] Added meaningful PR title and list of changes in the description
- [ ] Updated README / docs or opened a [documentation issue][create-documentation-issue-link] (if applicable)
- [ ] Opened [follow-up issue][create-issue-link] (if applicable)

### Code

- [ ] Wrote code and comments in English
- [ ] Added unit tests
- [ ] Removed waste on branch (e.g. `console.log`) and ran `npm run lint`

#### Frontend

- [ ] Added component tests (if component was changed)
- [ ] Considered and tested accessibility (if UI change was made)
- [ ] Checked / Updated Node.js engine requirements in `package.json` (if dependencies were changed)
- [ ] Tested changes using API gateway

#### Backend / EAI

- [ ] Added integration tests
- [ ] Updated database migration scripts (if changes to model were made)
- [ ] Added Swagger API annotations (if changes to API was made)

### Development Stack

- [ ] Checked functionality of the stack (if the stack was modified or images were changed)

## Screenshots (if UI was changed)
