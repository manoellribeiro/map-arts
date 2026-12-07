![Martp - ShowCase](https://github.com/user-attachments/assets/1380ef12-c2cb-40a1-9a71-c19a87ddea38)

<h1 align="center">Martp</h1>

<p align="center">
  <a href="https://www.gnu.org/licenses/gpl-3.0"><img alt="License" src="https://img.shields.io/badge/License-GPLv3-blue.svg"/></a>
  <a href="https://android-arsenal.com/api?level=23"><img alt="API" src="https://img.shields.io/badge/API-23%2B-brightgreen.svg?style=flat"/></a>
  <a href="https://github.com/manoellribeiro/map-arts/actions/workflows/pull_request.yml"><img alt="Build Status" src="https://github.com/manoellribeiro/map-arts/actions/workflows/pull_request.yml/badge.svg"/></a>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white"/>
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white"/>
  <a href="https://play.google.com/store/apps/details?id=manoellribeiro.dev.martp"><img alt="Google Play" src="https://img.shields.io/badge/Google%20Play-414141?logo=googleplay&logoColor=white"/></a>
</p>

<div align="center">
  <p align="center">
    Generate amazing interactive arts using geolocation
    <br />
    <a href="https://play.google.com/store/apps/details?id=manoellribeiro.dev.martp"><strong>Download at Play Store</strong></a>
    <br />
  </p>
</div>

> [!NOTE]
> Every art created on Martp can join the **Digital Exhibition**, a shared gallery where everyone can explore arts created from all around the world. Visit it at [martp.app/exhibition](https://martp.app/exhibition).

## Screenshots

<p align="center">
  <img src="previews/art-colorful-map.png" width="24%" alt="Colorful Map art"/>
  <img src="previews/art-pointillism.png" width="24%" alt="Pointillism art"/>
  <img src="previews/art-classic.png" width="24%" alt="Classic art"/>
  <img src="previews/success.png" width="24%" alt="Art saved"/>
</p>
<p align="center">
  <img src="previews/edit.png" width="24%" alt="Art settings"/>
  <img src="previews/gallery.png" width="24%" alt="Gallery"/>
  <img src="previews/profile.png" width="24%" alt="Profile and Digital Exhibition"/>
  <img src="previews/about.png" width="24%" alt="About"/>
</p>

<details>
<summary><b>Onboarding</b></summary>
<p align="center">
  <img src="previews/onboarding-1.png" width="24%" alt="Onboarding step 1"/>
  <img src="previews/onboarding-2.png" width="24%" alt="Onboarding step 2"/>
  <img src="previews/onboarding-3.png" width="24%" alt="Onboarding step 3"/>
</p>
</details>

### Printing on a Sunmi POS

The `posPrinterApp` build runs on Sunmi POS devices and adds a black and white **Printable Map** style. With that style, the "Save art" button becomes a **Print** button that prints the art, with its location and date, on the device's thermal printer.

<p align="center">
  <img src="previews/pos-printing.jpg" height="420" alt="Martp printing a map art on a Sunmi POS"/>
  <img src="previews/pos-printed-arts.jpg" height="420" alt="Two map arts printed on receipt paper"/>
</p>

## About The Project

Martp is an interactive art generator that uses geolocation as a user interaction interface. It is an open-source and educational project developed at the Federal University of Bahia by student Manoel Ribeiro. To learn more about the project, you can contact me on [LinkedIn](https://www.linkedin.com/in/manoellribeiro/), visit my GitHub, or check out the project repository.

### Features

* Uses the Processing android library to manipulate pixels of a static map image and creates a beautiful map art.
* Fetch static map images from Mapbox API.
* Use Android location services to get user location in real time.
* Share your arts through any social media as Whatsapp or Instagram.
* Pick an art style (**Colorful Map**, **Classic** or **Pointillism**), a color palette and a map zoom before creating.
* Tap the art to shuffle the colors until you find the best match.
* Keep every art in your personal gallery, stored on the device.
* Sign your arts with an optional username and send them to the Digital Exhibition.
* Available in English, Portuguese, Spanish, French and German.
* Print your arts on a Sunmi POS device with its built-in thermal printer.

## Download

Download the app at the [Google Play Store](https://play.google.com/store/apps/details?id=manoellribeiro.dev.martp).

<a href="https://play.google.com/store/apps/details?id=manoellribeiro.dev.martp"><img src="https://upload.wikimedia.org/wikipedia/commons/7/78/Google_Play_Store_badge_EN.svg" width="20%" alt="Get it on Google Play"/></a>

## Tech stack & Open-source libraries

- Minimum SDK level 23, target SDK 36.
- [Kotlin](https://kotlinlang.org/) based, with [Coroutines](https://github.com/Kotlin/kotlinx.coroutines) and [Flow](https://kotlinlang.org/docs/flow.html) for asynchronous work.
- [Processing for Android](https://android.processing.org/): renders the map arts by reading and changing the pixels of a static map image, in sketches such as `ColorfulMapSketch` and `PointillismMartpSketch`.
- Jetpack
  - [Jetpack Compose](https://developer.android.com/jetpack/compose) with [Material 3](https://m3.material.io/): the newer screens (onboarding, art settings, art creation, success). Older screens use the View system with ViewBinding.
  - Lifecycle: observes Android lifecycles and handles UI states on configuration changes.
  - ViewModel: holds UI state as a `StateFlow` and survives configuration changes.
  - [Navigation](https://developer.android.com/guide/navigation): moves between the main tabs.
  - [Room](https://developer.android.com/training/data-storage/room): stores the map arts, the color palettes and the user info locally.
  - [DataStore](https://developer.android.com/topic/libraries/architecture/datastore): stores the art settings and the onboarding flag.
  - [SplashScreen](https://developer.android.com/develop/ui/views/launch/splash-screen): app launch screen.
  - [Hilt](https://dagger.dev/hilt/): dependency injection.
- Architecture
  - MVVM (View - ViewModel - Model), with one UI state per screen.
  - Repository pattern: a single source of data for the ViewModels.
- [Retrofit](https://github.com/square/retrofit) & [OkHttp](https://github.com/square/okhttp): REST clients for the Mapbox, Geoapify and Martp APIs.
- [Gson](https://github.com/google/gson): JSON parsing for the network responses.
- [Google Play Services Location](https://developers.google.com/android/reference/com/google/android/gms/location/package-summary): fused location provider to get the user location.
- Android sensors: the gravity sensor moves the particles of the Particle System sketch (work in progress).
- [Firebase](https://firebase.google.com/)
  - Crashlytics and Analytics: crash and non-fatal error reports.
  - App Check with Play Integrity: protects the Martp API so only the real app can call it.
- [Lottie](https://github.com/airbnb/lottie-android): loading animations.
- [Sunmi Printer Library](https://developer.sunmi.com/): prints map arts on Sunmi POS devices (the `posPrinterApp` flavor only).
- Tests
  - [JUnit 5](https://junit.org/junit5/) and [MockK](https://mockk.io/) for unit tests, with [kotlinx-coroutines-test](https://github.com/Kotlin/kotlinx.coroutines/tree/master/kotlinx-coroutines-test).
  - [JaCoCo](https://www.jacoco.org/jacoco/): code coverage reports.

## Architecture

**Martp follows the MVVM architecture and the Repository pattern**, as in [Google's official architecture guidance](https://developer.android.com/topic/architecture).

```mermaid
flowchart LR
    subgraph UI["UI Layer"]
        direction TB
        Screens["Activities, Fragments<br/>& Compose screens"]
        Sketches["Processing sketches"]
        VM["ViewModels<br/>(StateFlow UI state)"]
        Screens -- events --> VM
        VM -- UI state --> Screens
        Screens --> Sketches
    end

    subgraph Data["Data Layer"]
        direction TB
        Repo["MartpRepository"]
        Services["Services<br/>(location, sensors,<br/>connectivity, printer)"]
        Room[("Room")]
        DataStore[("DataStore")]
        Remote["Mapbox · Geoapify<br/>Martp API"]
        Repo --> Room
        Repo --> DataStore
        Repo --> Remote
    end

    VM --> Repo
    VM --> Services
```

### Architecture Overview

- Each layer follows [unidirectional event and data flow](https://developer.android.com/topic/architecture/ui-layer#udf): the UI layer sends user events to the data layer, and the data layer exposes data back as streams.
- The data layer works on its own, so it can be tested without the UI.
- Errors are modeled as `Failure` types (for example `LocationDisabledFailure`), so every screen can show the right message and offer a retry.

### UI Layer

- The UI layer has the screens, built with Jetpack Compose or the View system, and the [ViewModels](https://developer.android.com/topic/libraries/architecture/viewmodel) that hold their state.
- Each ViewModel exposes one `UiState` as a `StateFlow`, and the screens only render that state.
- The art itself is drawn by a Processing sketch (`MartpSketch` and its subclasses), which reads the static map image and paints each pixel with the colors of the chosen palette.

### Data Layer

- `MartpRepository` is the single entry point for data. It fetches static map images, reverse geocodes the location, keeps the color palettes up to date and saves the arts.
- Arts, color palettes and user info live in Room, so the gallery works offline. Color palettes are refreshed from the Martp API in the background.
- Device features (location, sensors, connectivity and the printer) are wrapped in services behind interfaces, so ViewModels can be tested with fakes.

## Modularization

| Module | Responsibility |
| --- | --- |
| `:app` | Screens, ViewModels, sketches, repository, network and database. |
| `:core` | Shared building blocks used by the other modules: the `Failure` model and the `ErrorLogger`. |
| `:printer-hardware` | Sunmi POS printer integration. Only the `posPrinterApp` flavor depends on it. |

**Product flavors** keep the printer code out of the Play Store build:

- `normalApp`: the app published on Google Play.
- `posPrinterApp`: a build for Sunmi POS devices that can print the map arts.

## Testing & CI

- Unit tests use JUnit 5 + MockK and follow the Given/When/Then pattern.
- Every pull request to `main` runs the unit tests in [GitHub Actions](.github/workflows/pull_request.yml) and posts a JaCoCo coverage report on the PR. The check fails if overall coverage is below **80%**.
- Pushing a tag runs the tests and [publishes the release bundle to Google Play](.github/workflows/release.yml), including the "what's new" notes in five languages.

Run the tests locally with:

```sh
./gradlew testNormalAppDebugUnitTest :printer-hardware:testDebugUnitTest
```

## Open APIs

Martp uses the [Mapbox Static Images API](https://docs.mapbox.com/api/maps/static-images/) with custom map styles to get the image of the streets around the user. [Geoapify](https://www.geoapify.com/) is used as another static map provider. The Martp API stores the arts for the Digital Exhibition, serves the color palettes and reverse geocodes the location.

## Getting Started

If you want to just use Martp, you can download it at Google Play Store, but if you want to run the code on your machine, make modifications or contribute with the project, follow these steps.

### Prerequisites

You need to setup Android/Java environment on your machine, for that you should download [Android Studio on Android Developers](https://developer.android.com/studio). The project uses JDK 17.

### Installation

1. Get a free API Key at [Mapbox](https://www.mapbox.com/) and at [Geoapify](https://www.geoapify.com/)
2. Clone the repo
   ```sh
   git clone git@github.com:manoellribeiro/map-arts.git
   ```
3. Put your API Keys in `local.properties`
   ```properties
   MAPBOX_API_KEY=yourApiKeyHere
   GEOAPIFY_API_KEY=yourApiKeyHere
   # Optional: debug builds use http://localhost:8080/ when this is missing
   MARTP_API_BASE_URL=http://localhost:8080/
   ```
4. Add a `google-services.json` from your own Firebase project to the `app/` folder
5. Run the `normalAppDebug` build variant from Android Studio, or:
   ```sh
   ./gradlew :app:installNormalAppDebug
   ```

## Contributing

Contributions are what make the open source community such an amazing place to learn, inspire, and create. Any contributions you make are **greatly appreciated**.

1. Check the repo issues to see any suggestion of new features.
2. Fork the Project
3. Create your Feature Branch `git checkout -b feat/newFeature`
4. Commit your Changes `git commit -m 'feat: add some amazing new feature'`
5. Push to the Branch `git push origin feat/newFeature`
6. Open a Pull Request

## Find this repository useful? :heart:

Support it by joining the __[stargazers](https://github.com/manoellribeiro/map-arts/stargazers)__ for this repository. :star: <br>
Also, __[follow me](https://github.com/manoellribeiro)__ on GitHub for my next creations! 🤩

<!-- LICENSE -->
## License

Distributed under the GNU GENERAL PUBLIC LICENSE v3. See `LICENSE` for more information.

<!-- CONTACT -->
## Contact

Manoel Ribeiro - [Linkedin](https://www.linkedin.com/in/manoellribeiro/)

## Acknowledgments

* [Federal University of Bahia](https://www.ufba.br/)
* [Icon Lab UFBA](https://www.instagram.com/lab.icon/)
* [IHAC UFBA](https://ihac.ufba.br/pt/home/)
* [Steves Makerspace - Youtube Channel ](https://www.youtube.com/@StevesMakerspace)
* [Privacy Policy - Templates](https://github.com/ArthurGareginyan/privacy-policy-template)
