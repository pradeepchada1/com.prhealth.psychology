# MANOVIRA Assessment Governance

## Purpose

This document defines the safety, evidence, licensing and release controls for structured psychological assessment content in MANOVIRA. The current Guided Assessments are original self-reflection activities only. They are not standardised instruments, do not generate psychometric scores and must not be described as diagnostic or clinically validated.

## Assessment content classes

| Class | Meaning | Product behaviour |
|---|---|---|
| Guided reflection | Original prompts for personal exploration | May be offered with clear non-clinical wording; no score or norm |
| Educational self-check | Informal learning prompt or checklist | Descriptive feedback only; no clinical threshold or diagnosis |
| Validated instrument | A published instrument with evidence for a defined population and purpose | Disabled until licensing, translation, validation, clinical review and release approvals are recorded |
| Clinical diagnostic instrument | Tool intended to support clinical diagnosis or decisions | Not included in the consumer self-guided experience; requires a separately governed clinical service and qualified professional oversight |

## Required instrument registry metadata

Every instrument considered for future inclusion must have a reviewed registry record containing:

- Stable instrument ID and immutable content version.
- Full title, short description, construct and intended purpose.
- Content owner, author, publisher and source citation.
- Copyright/licence status, permission evidence, permitted use, territory, expiry and attribution text.
- Intended age range and any exclusions.
- Intended language and the evidence supporting each translation.
- Intended population, setting and administration conditions.
- Published reliability, validity and other relevant evidence, with citations and limitations.
- Norm sample details and permitted comparison population, if norms are authorised and appropriate.
- Scoring algorithm version, missing-answer rules, reverse-keyed items and interpretation limits, where legally permitted.
- Risks, accessibility considerations and safeguarding requirements.
- Reviewer identities/roles, review dates, approval status and next review date.
- Change history and a content checksum so a changed questionnaire cannot silently reuse an earlier approval.

No field may be invented to make a tool appear validated. Unknown evidence must be recorded as unknown.

## Release lifecycle

1. **Draft** — content is being authored; not visible in production.
2. **Rights review** — copyright, licence and permitted-use conditions are checked.
3. **Evidence review** — psychometric evidence and intended-use limitations are reviewed.
4. **Population review** — age, language, cultural and accessibility suitability are assessed.
5. **Safeguarding review** — consent, distress, referral language and foreseeable misuse are reviewed.
6. **Approved** — all required approvals are recorded for a specific immutable version.
7. **Retired** — no new sessions; historical records remain readable subject to retention/deletion policy.

An instrument is not production-eligible merely because it is present in source code. The runtime catalogue must fail closed for missing, expired or incomplete approvals.

## Age and consent safeguards

- Adult content must not be presented as suitable for children or adolescents.
- Child and teen assessments remain disabled until age-specific content, assent/consent, guardian involvement where legally required, privacy, safeguarding and local legal reviews are complete.
- Age eligibility is checked before the activity is shown and again before a session is saved.
- Do not infer age from behaviour or assessment answers.
- Explain purpose, optional participation, data use, local storage, deletion and limitations before a session begins.
- Users may stop without penalty. A partial session must not be represented as a completed assessment.
- Do not collect unnecessary sensitive details.

## Interpretation and safety rules

- Never present an assessment as a diagnosis or as proof that a person has or does not have a condition.
- Do not generate risk classifications, clinical cut-offs or treatment decisions from informal reflections.
- Do not compare users, rank them, or imply population norms without suitable evidence and permission.
- Keep observations descriptive, proportionate and traceable to the user's responses.
- Provide a route to human support when content may be upsetting; do not claim that MANOVIRA monitors emergencies or can intervene.
- If a future instrument includes safety-related questions, it requires a separate clinical and safeguarding protocol before implementation.

## Privacy and data handling

- Keep assessment responses on device in the offline-first product.
- Collect only information necessary for the stated purpose.
- Provide per-session deletion and the app-wide deletion control.
- Include assessment records in local backup/restore with a clear warning that exported JSON may be readable by others unless encryption is added.
- Do not include responses in analytics, advertising, crash reports or network requests.
- Version the content and interpretation rules so historical sessions are not silently reinterpreted after an update.

## Release checklist

A future validated instrument may be enabled only when all applicable items are complete:

- [ ] Rights and licensing evidence approved.
- [ ] Evidence and intended-use review completed by qualified reviewers.
- [ ] Age/population suitability documented.
- [ ] Each supported translation reviewed and supported by evidence.
- [ ] Scoring implementation independently checked against authorised scoring guidance.
- [ ] Missing-response and incomplete-session behaviour tested.
- [ ] Accessibility and distress/safeguarding review completed.
- [ ] Privacy, consent, retention, backup and deletion behaviour tested.
- [ ] User-facing wording explains limitations and when to seek professional support.
- [ ] Exact approved content version is locked and recorded.

## Current MANOVIRA release status

- The three Guided Assessments (Values & priorities, Personal strengths, Coping preferences) are original reflection activities.
- They use five response choices per prompt and optional notes.
- They intentionally provide no numerical psychological score, clinical label, diagnosis, norm comparison or prediction.
- They are currently restricted to the adult age group.
- The activity-level acknowledgement is not a substitute for legal consent or a formal clinical consent process.
- No third-party copyrighted questionnaire is bundled or represented as validated.
