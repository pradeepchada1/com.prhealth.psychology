# MANOVIRA Product Requirements

## Product identity
- Name: MANOVIRA
- Descriptor: Psychology, Self-Discovery & Wellness
- Tagline: Understand Yourself. Grow Within.
- Application ID: com.prhealth.psychology
- Visual direction: modern lavender, white, purple and teal.

## Core principles
- Offline-only core experience; no mandatory account, backend or cloud service.
- Native Android app using Kotlin and Jetpack Compose.
- Local-first persistence, export/restore and user-controlled deletion.
- Rules-based psychology engine in the initial release; no LLM dependency.
- Multilingual architecture; launch languages planned: English, Telugu and Hindi.
- Age-aware experiences for children, teens, adults and older adults.
- Professional, accessible and evidence-aware content.

## Feature scope
- Onboarding, profile, preferences and goals.
- Dashboard and personal growth overview.
- Mood tracking, emotions and triggers.
- Personality exploration and structured assessments.
- Emotional intelligence and thinking-pattern tools.
- Stress management, mindfulness, sleep and guided exercises.
- Private journal.
- Offline rules-based psychology companion.
- Psychology learning library and scenario simulations.
- Insights, progress reports and reminders.
- Safety resources and crisis-support information.

## Assessment and safeguarding requirements
- Do not activate copyrighted or licensed assessment instruments without permission.
- Validate instruments and translations for the intended age groups and populations.
- Obtain qualified psychology review before presenting scores as meaningful assessments.
- Never diagnose or imply that an assessment result is a clinical diagnosis.
- Do not apply adult questionnaires or norms to children.
- Child and teen features require specialist safeguarding, consent, legal and privacy review.

## Safety and privacy
- No claim of crisis detection or continuous monitoring.
- Clearly communicate limitations of any keyword/rules-based safety feature.
- Provide locally available support information; clearly indicate when calling a service requires connectivity.
- Personal journal, mood and assessment data remain on device by default.
- Use secure local storage, safe backup/restore and clear deletion controls.
- No analytics or external financial/health integrations in the offline core.

## Quality acceptance
- Main app launches in airplane mode.
- Mood, journal and local assessments work offline.
- Data survives process restart.
- Backup and restore are tested.
- Deletion removes the relevant local records.
- Accessibility, localization and device-size checks are completed.
- Security and expert content reviews precede production release.

## Technical architecture
- Kotlin, Jetpack Compose, Material 3, MVVM and repository pattern.
- Room for structured local data.
- DataStore for preferences.
- Modular feature-oriented architecture as the codebase grows.
- Java 17 toolchain.
