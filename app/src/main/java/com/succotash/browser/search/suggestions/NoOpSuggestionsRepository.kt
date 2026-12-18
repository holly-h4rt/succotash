package com.succotash.browser.search.suggestions

import com.succotash.browser.database.SearchSuggestion

/**
 * A search suggestions repository that doesn't fetch any results.
 */
class NoOpSuggestionsRepository : SuggestionsRepository {

    override suspend fun resultsForSearch(rawQuery: String) = emptyList<SearchSuggestion>()
}
