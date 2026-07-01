# Room generates code reflectively at build time; no special keep rules are needed
# for typical usage. Keep the entity so column/field names survive minification.
-keep class dev.ben.billtracker.data.** { *; }
