# Reflux: store pictures for 0.9.0-beta.6

Generated and checked on 2027-01-02. **Nothing was uploaded or submitted.** Made with LaunchFrame 2.0.0 from the development build of `8f9d2e3b2`, which still calls itself 0.9.0-beta.5: the version is raised only for the release.

The pictures are not in Git (`.gitignore`: `store-assets/**/*.png`). Git holds these texts, `release.json`, `source-screenshots/captures.json` and `working/`.

| Store | Set | Images | Captured on |
| --- | --- | --- | --- |
| Google Play | Phone | 6 | Emulator, 1080 × 2400 |
| Google Play | 7-inch tablet | 5 | Emulator, 1920 × 1200 |
| Google Play | 10-inch tablet | 5 | Emulator, 2560 × 1600 |
| Google Play | Android TV | 6 | Emulator with Google TV, 1920 × 1080 |
| Google Play | Feature graphic | 1 | From the 10-inch tablet's Home |
| Google Play | Icon, TV banner | 2 | The brand's own files |
| Amazon Appstore | Fire TV | 6 | **A physical Fire TV stick** |
| Amazon Appstore | Background | 1 | The Fire TV's Home, blurred to its colors |
| Amazon Appstore | Icons | 3 | The brand's own files |

Each store's order, headlines and alt texts: [google-play](google-play/README.md), [amazon-appstore](amazon-appstore/README.md). How each capture was made: [capture-plan.md](capture-plan.md). What proves each headline: [design-system.md](design-system.md). Checks: [validation-report.md](validation-report.md).

## The stores' rules, read again on 2027-01-02

- [Google Play](https://support.google.com/googleplay/android-developer/answer/9866151): 2 to 8 phone screenshots, each side 320 to 3,840 px; at least 4 for large screens, 1,080 to 7,680 px; at least 1 for TV, with no size given; PNG or JPEG without transparency. Feature graphic 1024 × 500, TV banner 1280 × 720, icon 512 × 512.
- [Amazon](https://developer.amazon.com/docs/app-submission/add-store-listing-information.html): 3 to 10 Fire TV screenshots and a background at 1920 × 1080, an icon at 1280 × 720, all without transparency; icons of 114 and 512 px.

## Files

| File | Size (px) | Bytes | SHA-256 |
| --- | --- | --- | --- |
| `amazon-appstore/fire-tablet-icons/01-small.png` | 114 × 114 | 2,543 | `7b0e7c286b43065b86de015842caf4a10b33c1c2cc15bb9dfcc186721205f7d2` |
| `amazon-appstore/fire-tablet-icons/02-large.png` | 512 × 512 | 15,296 | `d69b064357f023d2160ee526c06e390be68500bc92d1380a2ba4816e342be506` |
| `amazon-appstore/fire-tv-background/01.png` | 1920 × 1080 | 373,655 | `92ecda0e4dc5f918e8cbf80375f6f691a8375171a321e5e6fd08ab7900240e5a` |
| `amazon-appstore/fire-tv-icon/01.png` | 1280 × 720 | 47,485 | `c4a50f405c22e89ce564b930a9ed830fe1efb19a8a9ef0f52d281beedecb3a77` |
| `amazon-appstore/fire-tv/01.png` | 1920 × 1080 | 920,297 | `aa1e032b3c006e517793ed5008310694ebbb27a717128f1e553ef549d4e4cc05` |
| `amazon-appstore/fire-tv/02.png` | 1920 × 1080 | 594,042 | `fc118f294212c541c2b6af46354e07d91cf44cd5dfb5ccabe865b44ac5238b17` |
| `amazon-appstore/fire-tv/03.png` | 1920 × 1080 | 315,966 | `c7b3b78e8139356518bd5484c616b3f369bcf9942ccfdf6006a6383040dc6cc2` |
| `amazon-appstore/fire-tv/04.png` | 1920 × 1080 | 568,328 | `4252e74faab896998c976381c764a84134f59cd96cdbbc23360bdf146d1b0f77` |
| `amazon-appstore/fire-tv/05.png` | 1920 × 1080 | 826,031 | `63f90429b916833e5cc7c647ab21a8e5786575bb5eefc9ed240d328e722ff1fa` |
| `amazon-appstore/fire-tv/06.png` | 1920 × 1080 | 1,667,113 | `124ab5f69c8db74591ff9c4c1ea16d46eb0709a736e40b5e36323544a519d89f` |
| `google-play/app-icon/01.png` | 512 × 512 | 15,296 | `d69b064357f023d2160ee526c06e390be68500bc92d1380a2ba4816e342be506` |
| `google-play/feature-graphic/01.png` | 1024 × 500 | 264,531 | `13490c725908995434e0192d891c9a25be26b4971cfd5e2a0c4dc674ebcd0706` |
| `google-play/phone/01.png` | 1080 × 1920 | 1,183,901 | `c92dcb22ba47a479b7cd88a70731d42439ecbddfff295b385d7153bd6cf2cc31` |
| `google-play/phone/02.png` | 1080 × 1920 | 769,994 | `71d4543af113ff2bd4480b77d49623381302689f5e92b3e36c3ca8a914f6bf8c` |
| `google-play/phone/03.png` | 1080 × 1920 | 507,633 | `01083efd53cec4b7a7abe8514e491579b92171b04ee1314b29400cfbb1e7b217` |
| `google-play/phone/04.png` | 1080 × 1920 | 990,169 | `e9106e9e908795681aae97c33b62b35398d7c30d204051a95ce6d68dbeb9d3e1` |
| `google-play/phone/05.png` | 1080 × 1920 | 705,373 | `790787608c601aefafa8ab8db862d8b682452b72552508f6ed8a6be0717ad9b4` |
| `google-play/phone/06.png` | 1080 × 1920 | 333,692 | `113ddb27553d0429aabefba46d493798d63f486e0ae5732c81011196c433948b` |
| `google-play/tablet-10-inch/01.png` | 1920 × 1080 | 838,011 | `730da8ea02b64cf672c3d3f6662eb0a7165630f17caf25773042e02cebdd5818` |
| `google-play/tablet-10-inch/02.png` | 1920 × 1080 | 918,981 | `69b5d053cc052fa38257f3a87f89d3a47c9a6b56340b3f3ad00901f06c766665` |
| `google-play/tablet-10-inch/03.png` | 1920 × 1080 | 594,333 | `68ee5d7c55aeceadd35d53665c6379646778e4df566fcb047a780d5a9a6a7d99` |
| `google-play/tablet-10-inch/04.png` | 1920 × 1080 | 821,013 | `14c2a29ce33a5acb2ce94f3eb755b95590e75bce31db0eaebe8e60dabbe66c10` |
| `google-play/tablet-10-inch/05.png` | 1920 × 1080 | 1,099,507 | `4b390a3930d2e48f99db7630a5b4b1f24995c78adc619cf351529f1bec8d6eac` |
| `google-play/tablet-7-inch/01.png` | 1920 × 1080 | 1,020,305 | `c6d60ebed650eb1b21f3b94023bd77e70bc4413b4dfb0fcbaa316c8915440ce8` |
| `google-play/tablet-7-inch/02.png` | 1920 × 1080 | 1,032,060 | `00f453210571642324f8e964dac90a7369b4196305c8c38279b613086533117b` |
| `google-play/tablet-7-inch/03.png` | 1920 × 1080 | 586,237 | `1190e4a8815b7b4d0dccc5183869e896b848426581e3d23413770b44b90523e8` |
| `google-play/tablet-7-inch/04.png` | 1920 × 1080 | 1,091,510 | `66fe6c228603e2f7979616efcba29898541aadb975177ab8c5d6f6cd77c853e5` |
| `google-play/tablet-7-inch/05.png` | 1920 × 1080 | 869,654 | `e51cd89451a3e815b39234f7b2432878f34ade3b6e9de71e64ab703b63a49b58` |
| `google-play/tv-banner/01.png` | 1280 × 720 | 47,485 | `c4a50f405c22e89ce564b930a9ed830fe1efb19a8a9ef0f52d281beedecb3a77` |
| `google-play/tv/01.png` | 1920 × 1080 | 889,715 | `6567d18c7cc53e7dde902ee0df235ee6bfe452f4755c9415a70ae68328b1f89d` |
| `google-play/tv/02.png` | 1920 × 1080 | 573,771 | `77a7768dc04d233961e635c5a2b13e665853f179f16796255ee926f63502012b` |
| `google-play/tv/03.png` | 1920 × 1080 | 319,432 | `df81afab93a5285131708332e745a6c0a5eb62563be1cb3ce2bda559ac13fe8c` |
| `google-play/tv/04.png` | 1920 × 1080 | 566,239 | `e2b2c3b41a3c9e65bfe1eee463460ddc042ec26d25ec8194439fbac6ac37a662` |
| `google-play/tv/05.png` | 1920 × 1080 | 799,813 | `9b1863f6d4c86a5d0a99e3c280e53699bbedbeef2bed684d2f1227f3e2cc5ed5` |
| `google-play/tv/06.png` | 1920 × 1080 | 1,586,635 | `11ad876671c827e8e161264decc78c362c0247a2e172d7d960163fcba3a8882e` |
