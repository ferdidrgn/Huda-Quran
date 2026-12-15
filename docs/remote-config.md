# Operational Remote Config infrastructure

Android provider: `AndroidOperationalConfig.initialize(context, debug)`; the application bootstrap must call this explicitly. It requires an initialized FirebaseApp and the project's public Firebase client configuration. No server credential belongs in these parameters. Default and already activated values are published first; fetch/activation failure retains the last valid snapshot. Debug fetch interval is zero, release one hour, fetch timeout five seconds. Fetch success is not proven until checked against the actual Firebase project.

Shared read API: `OperationalConfigStore.state` (`StateFlow<OperationalConfig>`). Fields are validated individually and invalid values retain their previous valid value.

| Key | Default | Accepted |
| --- | --- | --- |
| ads_enabled | true | true / false |
| list_ad_interval | 10 | 5 or 10 |
| interstitial_cooldown_seconds | 300 | 300 through 86400 |
| maintenance_enabled | false | true / false |
| minimum_supported_version_code | 0 | 0 through 2100000000 |

This commit provides infrastructure only. Consumers must separately bind advertisement visibility and inventory cleanup, feed spacing, cooldown, maintenance UI and update gates. Subscription and consent gates always remain authoritative; Remote Config never grants consent or cancels an ad-free entitlement. Existing reading-screen ad caps must not be bypassed by a smaller remote interval. Maintenance/update values currently have no blocking UI until that integration is completed. No claim of full feature rollout is made.

iOS and web have no Firebase provider in this change and retain shared defaults. Firebase console parameters, targeting and production acceptance are external setup. Android bootstrap integration, build/test and device fetch validation are delegated to the leader. Five common model tests cover defaults, valid values, preserved last-valid values, unsafe cooldowns and invalid intervals/version codes; they have not been run by this author.

Official reference reviewed: https://firebase.google.com/docs/remote-config/android/get-started . SDK dependency is Android-only and aligned through the existing Firebase BOM.
