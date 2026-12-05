# Changelog

All notable changes to this project are documented in this file.


## Unreleased

### Reverts

- **csharp**: keep the original Math.Round rounding ([8ea16d62](https://github.com/tfkfan/time-deposit-take-home-kata/commit/8ea16d62b44ba7a77bd4362cd84879112e6495fa))
- **python**: keep the original round() rounding ([b4428de9](https://github.com/tfkfan/time-deposit-take-home-kata/commit/b4428de99caff142e19e5c4a07d73d9f9886d849))
- **typescript**: keep the original Math.round rounding ([50edcdd0](https://github.com/tfkfan/time-deposit-take-home-kata/commit/50edcdd039e64e38d209dc2b2f61935360078eef))


### Bug Fixes

- **csharp**: round interest half-up to 2dp like the Java reference ([71e97814](https://github.com/tfkfan/time-deposit-take-home-kata/commit/71e978145183f82bb8da938bb08855694c57f7f5))
- **python**: round interest half-up to 2dp like the Java reference ([ca79be5c](https://github.com/tfkfan/time-deposit-take-home-kata/commit/ca79be5c1a79ad7bc8d35b7ee67b6a86a13e5ae0))
- **typescript**: round interest half-up to 2dp like the Java reference ([38d4c4b8](https://github.com/tfkfan/time-deposit-take-home-kata/commit/38d4c4b8777f6be7807935a28e15135f5611afa5))
- **typescript**: correct TimeDeposit construction in index.ts ([d91415dd](https://github.com/tfkfan/time-deposit-take-home-kata/commit/d91415dd13193e01117ea3d7465b651890fdd20f))
- **typescript**: compute age from calendar days so local-midnight dates are not off by one ([a2845e8d](https://github.com/tfkfan/time-deposit-take-home-kata/commit/a2845e8d23de2dc7d52cfbcd3b0c04232407c92a))


### Features

- **csharp**: replace Days with OpenedDate and as-of date in UpdateBalance ([99412bbc](https://github.com/tfkfan/time-deposit-take-home-kata/commit/99412bbc21fa01ff22d59ecb48fc5330b7fc97c9))
- **java**: replace days with openedDate and as-of date in updateBalance ([70360ffa](https://github.com/tfkfan/time-deposit-take-home-kata/commit/70360ffa59d6ae7bf90b231c7463c4926b7e4157))
- **kotlin**: replace days with openedDate and as-of date in updateBalance ([e70ba41b](https://github.com/tfkfan/time-deposit-take-home-kata/commit/e70ba41b7a05cebba41338a043bdc8a3bedd6d35))
- **kotlin**: initial setup, rules, workflow ([cf662f32](https://github.com/tfkfan/time-deposit-take-home-kata/commit/cf662f32a041a8ca4738452dfb5bf85f2ee60cf4))
- **kotlin**: implementation full-project change proposal ([9621fb3a](https://github.com/tfkfan/time-deposit-take-home-kata/commit/9621fb3ac292a8c6693f705407191d9124d5d087))
- **kotlin**: Service implementation ([1b2e1e90](https://github.com/tfkfan/time-deposit-take-home-kata/commit/1b2e1e90852bef6c97701beacce11186a2cf9c33))
- **kotlin**: Added external integrational cucumber tests ([77a4ba4a](https://github.com/tfkfan/time-deposit-take-home-kata/commit/77a4ba4a530e52c07f103fd4bc5be5dcc27e4c61))
- **kotlin**: Added errors handling ([be841b3c](https://github.com/tfkfan/time-deposit-take-home-kata/commit/be841b3cb4f3a9b5343b7d9e6f6edea286f43c49))
- **kotlin**: Added drools based rules with legacy supported ([d693067b](https://github.com/tfkfan/time-deposit-take-home-kata/commit/d693067b3635d17c1b38c36770cb48edc56f3d2d))
- **python**: replace days with openedDate and as-of date in update_balance ([f4194aee](https://github.com/tfkfan/time-deposit-take-home-kata/commit/f4194aee7a8aa66c8b9c1622af4ecf2abbe68d14))
- **typescript**: replace days with openedDate and as-of date in updateBalance ([b6976b61](https://github.com/tfkfan/time-deposit-take-home-kata/commit/b6976b61254ac654f4ff7b799ecdba950de62e9f))


### Code Refactoring

- **csharp**: align parameter and test class naming with the other starters ([fedeb03e](https://github.com/tfkfan/time-deposit-take-home-kata/commit/fedeb03e0d45d1a176d553af1e90eef6957f0243))


### Chores

- **typescript**: remove committed yarn-error.log ([a5177645](https://github.com/tfkfan/time-deposit-take-home-kata/commit/a517764593b652fc4e4fbf9ee6ef1e24a7bc6e1c))
- remove committed IDE files and ignore them ([d1925829](https://github.com/tfkfan/time-deposit-take-home-kata/commit/d1925829640aababbf6f8ef646dc6ece9c173fc8))


### Documentation

- clarify interest assumptions and submission deliverables ([3c0acf86](https://github.com/tfkfan/time-deposit-take-home-kata/commit/3c0acf86e86060236a5fbf7917da0421e9ce7595))
- state that each run adds interest only when the day threshold is met ([2e8ccf3b](https://github.com/tfkfan/time-deposit-take-home-kata/commit/2e8ccf3bbbc1168c98fcf2ee00dd4fece8822648))
- drop interest-runs block; the existing rules already cover it ([d1b8b968](https://github.com/tfkfan/time-deposit-take-home-kata/commit/d1b8b9686b356a18d1c6b0d71a59a7784877d951))
- rewrite README around the date model and the code as source of truth ([27d6803b](https://github.com/tfkfan/time-deposit-take-home-kata/commit/27d6803b6b5f8f3b1a3314b6822581970ade1e3d))
- clarify per-run interest wording and rounding reference in README ([846cb5a2](https://github.com/tfkfan/time-deposit-take-home-kata/commit/846cb5a2afcc52d6a1cb40567cae770f70f9b282))
- align README stamping wording, assumptions reference and prerequisites ([2ee988e6](https://github.com/tfkfan/time-deposit-take-home-kata/commit/2ee988e6e9711ccf5c1b51fc5a7455982657d6c1))
- drop permission wording about changing the starter classes ([ecd5dcf5](https://github.com/tfkfan/time-deposit-take-home-kata/commit/ecd5dcf5fb33f5d6ce7fca943a0776b6ae229f7e))
- drop the withdrawals statement and slim AI_USAGE.md ([d56e7e6f](https://github.com/tfkfan/time-deposit-take-home-kata/commit/d56e7e6f6331608878c4cd8a3a816d2aba6c6c39))


### Build System

- **kotlin**: version ([10147d29](https://github.com/tfkfan/time-deposit-take-home-kata/commit/10147d297cdbd891fb22686eb765bedef96dc592))
- **kotlin**: version ([43ae9867](https://github.com/tfkfan/time-deposit-take-home-kata/commit/43ae986773c5b325fdb1011864d0cb96669c3c4b))

