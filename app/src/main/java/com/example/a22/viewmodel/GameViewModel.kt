package com.example.a22.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.a22.data.Card
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel : ViewModel() {

    private val _cards = mutableStateListOf<Card>()
    val cards: List<Card> = _cards

    private var firstSelectedIndex: Int? = null
    private var secondSelectedIndex: Int? = null

    private val _moves = mutableStateOf(0)
    val moves: Int = _moves.value

    private val _matchedPairs = mutableStateOf(0)
    val matchedPairs: Int = _matchedPairs.value

    private val _isGameOver = mutableStateOf(false)
    val isGameOver: Boolean = _isGameOver.value

    private val _isProcessing = mutableStateOf(false)
    val isProcessing: Boolean = _isProcessing.value

    private val emojis = listOf(
        "🐶", "🐱", "🐭", "🐹", "🐰", "🦊",
        "🐻", "🐼", "🐨", "🐯", "🦁", "🐮",
        "🐷", "🐸", "🐵", "🐔", "🐧", "🐦"
    )

    init {
        startNewGame()
    }

    fun startNewGame() {
        _cards.clear()
        val selectedEmojis = emojis.shuffled().take(18)

        val deck = mutableListOf<Card>()
        selectedEmojis.forEachIndexed { index, emoji ->
            deck.add(Card(index * 2, emoji))
            deck.add(Card(index * 2 + 1, emoji))
        }
        deck.shuffle()
        deck.forEachIndexed { index, card ->
            _cards.add(card.copy(id = index))
        }

        firstSelectedIndex = null
        secondSelectedIndex = null
        _moves.value = 0
        _matchedPairs.value = 0
        _isGameOver.value = false
        _isProcessing.value = false
    }

    fun onCardClick(index: Int) {
        if (_isProcessing.value) return

        val card = _cards[index]
        if (card.isFlipped || card.isMatched) return

        if (firstSelectedIndex == null) {
            flipCard(index)
            firstSelectedIndex = index
        } else if (secondSelectedIndex == null) {
            flipCard(index)
            secondSelectedIndex = index
            _moves.value++

            _isProcessing.value = true
            checkMatch()
        }
    }

    private fun flipCard(index: Int) {
        val card = _cards[index]
        _cards[index] = card.copy(isFlipped = true)
    }

    private fun checkMatch() {
        val first = firstSelectedIndex!!
        val second = secondSelectedIndex!!

        val firstCard = _cards[first]
        val secondCard = _cards[second]

        if (firstCard.emoji == secondCard.emoji) {
            _cards[first] = firstCard.copy(isMatched = true, isFlipped = true)
            _cards[second] = secondCard.copy(isMatched = true, isFlipped = true)
            _matchedPairs.value++

            firstSelectedIndex = null
            secondSelectedIndex = null
            _isProcessing.value = false

            if (_matchedPairs.value == 18) {
                _isGameOver.value = true
            }
        } else {
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (firstSelectedIndex != null && secondSelectedIndex != null) {
                    _cards[first] = firstCard.copy(isFlipped = false)
                    _cards[second] = secondCard.copy(isFlipped = false)
                }
                firstSelectedIndex = null
                secondSelectedIndex = null
                _isProcessing.value = false
            }, 1000)
        }
    }
}