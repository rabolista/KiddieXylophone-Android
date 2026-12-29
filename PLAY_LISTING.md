# Kiddie Xylophone 7.1 — Google Play listing

Version **7.1** (versionCode **2**). Application id `com.rabolista.kiddiexylophone`. Android 7.0 (API 24) and up. targetSdk 36, which meets Google Play's requirement that new apps target Android 16 (API 36) or higher as of August 31, 2026. The project compiles against API 37 because current Jetpack libraries require it.

Copy the fields below into Play Console. Character counts are checked against the Play limits.

This update adds a child-directed AdMob banner. Every Play Console answer that previously said the app has no ads or collects no data must change before this version is published. The hosted privacy policy at https://rabolista.github.io/privacy-policies/kiddie-xylophone/ must also be updated to match `PRIVACY_POLICY.md`.

## Store listing

| Field | Value | Limit |
| --- | --- | --- |
| App name | Kiddie Xylophone | 30 |
| Short description | A rainbow xylophone for little hands. Play songs, Echo, and record. | 80 |
| Full description | See below | 4000 |
| Category | Music | |
| Tags | Education, Kids | |

**Short description (67 characters)**

> A rainbow xylophone for little hands. Play songs, Echo, and record.

**Full description**

> Kiddie Xylophone turns a phone or tablet into a bright rainbow xylophone made for little hands.
>
> PLAY
> • 8 colourful bars, from low C to high C
> • Tap a bar, or slide a finger across them for a glissando
> • Two hands can play at once
> • Choose a sound: Xylophone, Marimba, Bells or Music Box
> • Show note names as C D E, Do Re Mi, or turn them off
>
> LEARN SONGS
> • 8 favourite children's songs, including Twinkle Twinkle Little Star, Mary Had a Little Lamb, Row Row Row Your Boat, London Bridge, Jingle Bells and Ode to Joy
> • Tap Listen to hear the song, then Play along
> • The next bar glows, so even beginners know what to tap
> • Earn up to 3 stars per song
>
> ECHO MEMORY GAME
> • The xylophone plays a tune. Can your child play it back?
> • Every round adds one more note
> • Easy mode uses just 4 bars; Normal uses all 8
> • Beat your best score
>
> RECORD YOUR OWN MUSIC
> • Tap Record, play a tune, and save it with a name
> • Play your songs back any time
> • Rename or delete them whenever you like
>
> MADE FOR KIDS AND FAMILIES
> • A small banner ad can appear on the Songs list and Settings, away from the bars
> • Ads are child-directed, G-rated, and not personalized
> • No ads on Play, song play-along, Echo, or while recording
> • No in-app purchases
> • The music features have no links out of the app, but tapping an ad may open a website or app store
> • Google's ad service may receive an app identifier or other device identifiers
> • No account and no sign-in
> • Stars, scores and recordings stay on the device
> • Music works without internet
> • Songs are traditional and in the public domain
> • Every sound is created inside the app. There are no downloaded audio files
>
> Grown-ups can read the same notes in Settings.

## Graphics

| Asset | File | Size |
| --- | --- | --- |
| App icon | `play-assets/icon-512.png` | 512×512 |
| Feature graphic | `play-assets/feature-graphic-1024x500.png` | 1024×500 |
| Phone screenshots | `play-assets/phone/` | 1080×1920 |

Screenshots, in order: free play, songs, play-along, Echo, settings.

The current screenshots were taken before ads were added. Recapture Songs and Settings after a banner is visible, so the listing matches the app.

## Release notes (500 max)

> Version 7.1 adds a small banner ad on the Songs list and Settings. Ads are child-directed, G-rated, and not personalized. Play, song practice, Echo, and recording stay ad-free. Music still works offline.

## Store settings

- **Ads:** Yes
- **In-app purchases:** No
- **News app:** No
- **Government app:** No
- **Contains ads declaration:** Yes. The app contains ads.
- **Advertising ID:** No. The merged manifest does not include `com.google.android.gms.permission.AD_ID`, and ad requests are child-directed so the advertising ID is not transmitted.
- **Content rating:** Start the IARC questionnaire again. Answer **Yes** to ads / advertising. Keep None / No for violence, fear, sexuality, language, controlled substances, crude humor, gambling, and unrestricted user interaction. Recordings stay on the device and are not shared. Expected IARC rating: Everyone / 3+, subject to the updated ads answer.
- **Target audience:** Ages 5 and under, 6–8, and 9–12. The app is primarily child-directed.
- **Designed for Families:** Yes. Child-directed G-rated non-personalized banner ads from the Families self-certified Google Mobile Ads SDK, no purchases, no external links, no social features.
- **Teacher Approved:** Apps that comply with Families policies can still be considered. Teachers rate how ads affect children under 13. Do not show the Teacher Approved badge until Google grants it.
- **Privacy policy URL (Play Console only, not linked inside the app):** https://rabolista.github.io/privacy-policies/kiddie-xylophone/
- **Copyright:** 2026 RabSoft

## Data safety

Answer **Yes** to “Does your app collect or share any of the required user data types?” The Google Mobile Ads SDK collects and shares the types below automatically, according to [Google's Play data disclosure](https://developers.google.com/admob/android/privacy/play-data-disclosure). That page currently documents SDK 25.6.0; this app uses 25.5.0, and the listed automatic collection is the same set Google describes for the current SDK. RabSoft does not collect extra data of its own.

| Question | Answer |
| --- | --- |
| Data collected | Yes |
| Data shared | Yes. The SDK shares the collected data with Google for ads. |
| Encrypted in transit | Yes. Google documents TLS for all user data collected by the SDK. |
| Users can request deletion | No in-app deletion request for SDK data. Uninstalling the app removes stars, scores, and recordings stored on the device. |
| Account creation | No |
| Ads or tracking | Contains ads. No personalized ads. Advertising ID is not used. |
| Microphone | Not used. Tunes are stored as note numbers and times, not as microphone audio. |

Declare these data types as **collected and shared**, processed **not ephemerally** (Google's disclosure does not describe this collection as ephemeral), **required** while ads can be requested (there is no in-app opt-out), for **Advertising or marketing**, **Analytics**, and **Fraud prevention, security, and compliance**:

| Data type | Why |
| --- | --- |
| Location → Approximate location | The SDK collects the device IP address, which may be used to estimate general location. Play requires inferred approximate location to be disclosed here. The app does not request location permission. |
| App activity → App interactions | The SDK collects user product interactions, including app launch, taps, and video views. |
| App info and performance → Crash logs | Included in the SDK's diagnostic collection. |
| App info and performance → Diagnostics | The SDK collects crash logs, app launch time, hang rate, and energy usage. |
| Device or other IDs → Device or other IDs | The SDK collects the app set ID and, if applicable, identifiers related to signed-in accounts on the device. Do **not** declare the advertising ID: the app removes the AD_ID permission and does not transmit AAID. |

Do not declare precise location, personal info, financial info, health, messages, photos, audio, files, calendar, contacts, or web browsing. The app itself still stores stars, scores, settings, and recordings only on the device.

The manifest requests `INTERNET` and `ACCESS_NETWORK_STATE` so ads can load. Music does not need those permissions. The merged manifest does not include `com.google.android.gms.permission.AD_ID`, and the Privacy Sandbox ad-services permissions from the ads SDK are removed.

## App content questionnaire (Families)

- Designed for children: Yes
- Ads: Yes. Banner ads only, from Google Mobile Ads SDK (`play-services-ads`) 25.5.0, which is covered by the Families Self-Certified Ads SDK Program (`play-services-ads` 19.0.0 or later). No mediation and no other ad network. The AdMob console limits this app to G-rated ads. Child-directed treatment is set in the app because AdMob has no app-level child-directed switch.
- Ad format: one small banner on the Songs list and one on Settings. No interstitial, app-open, or rewarded ads. No ads on Play, song play-along, Echo, or while recording.
- Personalized / interest-based ads: No
- Ad content rating: G
- In-app purchases: No
- External links, social, or chat: No
- User-generated content shared with other users: No
- Analytics / crash SDKs that identify a child: The ads SDK collects diagnostic data as disclosed above. No separate analytics SDK.
- Precise location: No
- Advertising ID transmitted: No

## Play Console answers that must change from 7.0

1. Store listing full description: remove “No ads” and “No data collected”; describe the banner and the remaining promises.
2. Release notes: replace the 7.0 “no ads, and no data collected” text.
3. Ads / Contains ads: No → Yes.
4. Advertising ID declaration: the app does not use advertising ID.
5. Content rating questionnaire: ads question No → Yes.
6. Designed for Families notes: the app now contains Families-compliant ads.
7. Teacher Approved notes: ads are present and must be judged under Families ads rules.
8. Data safety: “collect or share” No → Yes, then complete the types, sharing, encryption, purposes, and required/optional answers above.
9. Target audience / Families ads questions: Ads No → Yes, and confirm a self-certified ads SDK.
10. Privacy policy URL content: the hosted policy must describe AdMob collection before this version is published.
