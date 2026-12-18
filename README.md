# MyStuff

A personal inventory application for Android that records a person's belongings and reports what
each of them is worth at the present date rather than what was paid for it. The purchase price,
the age of the item and a configurable yearly rate of depreciation are combined into a current
value, which is shown in the list, in the totals and in the category chart.

![The items list](images/items.png)

The application was written for the module Mobile Application Development (COMP07170) at ATU Sligo.
It is implemented in Kotlin with Jetpack Compose, Material 3, Room, CameraX and WorkManager.

## Clickable prototype

The interface was designed before implementation and the design is published as a clickable
prototype. The link is public and view only, and it opens without an account:

https://design.penpot.app/?screen=viewer&file-id=abd6e11f-0a53-80b6-8009-1cc7a2bd5c56&page-id=abd6e11f-0a53-80b6-8009-1cc7a2bd5c57&section=interactions&frame-id=b18f56f9-0993-80ac-8009-1cc987bce585&index=0&share-id=016358a9-1f98-4a80-9207-a899434792e2

A tap anywhere on a screen advances to the next one, so the eight screens can be walked in seven taps.

## Rationale

A record of possessions that stores only the purchase price loses its usefulness as soon as the
items begin to age. The figure that matters for insurance, for resale and for an honest view of
what has been spent is the value at the present date, and that figure cannot be entered once and
left alone, because it changes with time rather than with user action. The application therefore
treats depreciation as a property of the data model and not as a presentational detail: the value
is stored, recalculated on a schedule and read by every screen from the same place.

## Features

* Each item holds a name, a category, a purchase price, a purchase date, a photograph and a stored current value.
* The current value is derived from the age of the item and a yearly rate that the user controls.
* A background task recalculates every stored value once a week, including when the application is closed.
* Photographs are captured in the application and written to its own storage, while the database holds only the path.
* The portfolio screen reports the total paid, the total current value and the difference between them, grouped by category and drawn as a bar chart.
* A light and a dark colour scheme are defined, and no screen contains a hard coded colour.
* All data remains on the device. The application requires no account and makes no network requests.

## Method of operation

The rule that governs value is implemented as a single pure function, and the rest of the
application is arranged around it.

1. An item is entered through a form that validates its fields before the save action is enabled.
2. Room writes one row to the database, and any photograph is written to the application's own files.
3. The function `currentValueOf()` receives the price, the purchase date and the yearly rate, and
   returns the value at the present date. An item loses the same proportion of its price each year
   and is not permitted to fall below one tenth of it. The default rate is ten percent a year and
   may be set as high as fifty.
4. The list, the detail screen and the portfolio read the stored value, which prevents the three
   from reporting different figures for the same item.
5. A periodic WorkManager request runs every seven days, recalculates every row and writes back
   only those rows whose value has changed.

![The portfolio screen](images/portfolio.png)

## Screens

| Screen | Purpose |
|---|---|
| Items list | Every item as a single card, with its photograph, category and present value |
| Item detail | One item in full, with edit and delete actions in the top bar |
| Add and edit | A single form used for both operations, with saving disabled until the input is valid |
| Camera | A live preview, a capture control and guidance derived from the light and motion sensors |
| Portfolio | Totals, the difference between them, a category chart and the same figures in readable form |
| Settings | The yearly rate of depreciation and the state of the weekly background task |

The items list, the portfolio and the settings screen are the three top level destinations of the
bottom navigation bar.

## Implementation notes

* Navigation is handled by a single NavHost from Navigation Compose. The state of each top level
  destination is retained separately, so moving between tabs does not reset a scrolled list.
* Each screen is backed by a view model that exposes its state as a StateFlow, which the composables
  collect. Entered input therefore survives a configuration change such as a rotation.
* A repository separates the view models from Room, which allows the background worker to reuse the
  same data access as the user interface.
* The depreciation rule contains no Android types, so it is tested on the Java virtual machine
  without an emulator.
* The camera screen uses the preview and the capture use cases of CameraX, and the orientation of
  a captured photograph is read back from the Exif data of the saved file.
* The two settings are held in a preferences file, as the database is reserved for the items.

![The camera screen](images/camera.png)

## Testing

The project contains seven unit tests and thirteen instrumented tests.

* `DepreciationTest` examines the value rule for a purchase made on the present date, for one year,
  for half a year, for a period long enough to reach the lower limit, for a rate of zero, for a date
  in the future and for the rounding of the result to cents.
* `ItemFormStateTest` examines the conditions under which the form is considered valid.
* `ItemDaoTest` exercises insertion, retrieval, update, deletion, the totals and the grouping by
  category against an in memory database.
* `ItemsListContentTest` examines what the list presents while the database is being read, when it
  is empty and when it holds items, and what it reports when a card or the add control is tapped.

```bash
gradlew test                  # unit tests, no device required
gradlew connectedAndroidTest  # Room and Compose tests, an emulator or device is required
```

Gradle uninstalls the application after an instrumented run, which clears the database on that
device. These tests should therefore be run before demonstration data is entered.

## Limitations

* A single straight line rule is applied to every category, although different kinds of property
  lose value in different ways.
* The lower limit of one tenth of the purchase price is an assumption rather than a measured figure.
* Photographs may be captured only through the camera. Import from the device gallery is not supported.
* The seven categories are fixed and cannot be extended by the user.
* The data is held on one device. There is no account, no synchronisation and no backup, and
  uninstalling the application removes the data with it.

## Building and running

Android Studio is required, together with a device or emulator running Android 8.0 or later.

```bash
git clone https://github.com/Mausina/App.git
cd App
gradlew assembleDebug
```

The project is then opened as a folder in Android Studio and run in the usual way. The camera
permission is requested the first time the camera screen is opened.

## Technology

* Kotlin, Java 17, minimum API level 26, compiled and targeted against API level 36
* Jetpack Compose with Material 3, Navigation Compose and the lifecycle and view model Compose libraries
* Room with KSP for persistence
* CameraX with ExifInterface for photography
* WorkManager for the weekly recalculation
* JUnit, Espresso and the Compose test library
