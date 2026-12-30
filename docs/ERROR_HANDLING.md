# Error Handling

- Domain operations return `AppResult.Success<T>` or `AppResult.Error(message, cause)`.
- UI screens render explicit loading (`StateLoadingView`), empty (`StateEmptyView`), error (`StateErrorView`), and offline (`OfflineBanner`) states.
- Errors never expose raw cryptographic keys, tokens, or internal secrets.
