# AI usage note
AI (Claude) generated the code, tests and docs from my written requirements.
AI compiled and tested the plain-Java logic; Spring, database and UI needed local checking.
Real AI mistake: "How many OPP-102 units are left?" was parsed as -102 units.
It was caught by probing a natural question after 6 tests had already passed.
Fix: the unit pattern now ignores opportunity IDs; a regression test was added.
