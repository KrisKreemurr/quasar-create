package com.simibubi.create.foundation.gui;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.client.StringSplitter;
import net.minecraft.util.Util;

/**
 * Cursor and selection editing over a string held elsewhere (the clipboard screen's entries).
 *
 * <p>Quasar MC (Minecraft 26.4): vanilla's {@code TextFieldHelper} is gone; this keeps the
 * operations Create's clipboard editor uses, with the same names and behaviour: a cursor and a
 * selection anchor, edits that replace the selection, and moves that optionally extend it.
 */
public class TextEditHelper {
	private final Supplier<String> getText;
	private final Consumer<String> setText;
	private final Supplier<String> getClipboard;
	private final Consumer<String> setClipboard;
	private final Predicate<String> validator;
	private int cursorPos;
	private int selectionPos;

	public TextEditHelper(Supplier<String> getText, Consumer<String> setText, Supplier<String> getClipboard,
						  Consumer<String> setClipboard, Predicate<String> validator) {
		this.getText = getText;
		this.setText = setText;
		this.getClipboard = getClipboard;
		this.setClipboard = setClipboard;
		this.validator = validator;
		setCursorToEnd();
	}

	public void insertText(String text) {
		String current = getText.get();
		int start = Math.min(cursorPos, selectionPos);
		int end = Math.max(cursorPos, selectionPos);
		start = Math.clamp(start, 0, current.length());
		end = Math.clamp(end, 0, current.length());
		String updated = new StringBuilder(current).replace(start, end, text).toString();
		if (validator.test(updated)) {
			setText.accept(updated);
			cursorPos = selectionPos = Math.min(updated.length(), start + text.length());
		}
	}

	public void copy() {
		setClipboard.accept(getSelected());
	}

	public void paste() {
		insertText(getClipboard.get());
		resetSelectionIfNeeded();
	}

	public void cut() {
		setClipboard.accept(getSelected());
		deleteSelection();
	}

	public void selectAll() {
		selectionPos = 0;
		cursorPos = getText.get().length();
	}

	public void removeCharsFromCursor(int count) {
		if (isSelecting()) {
			deleteSelection();
			return;
		}
		String current = getText.get();
		int target = Util.offsetByCodepoints(current, cursorPos, count);
		int start = Math.min(cursorPos, target);
		int end = Math.max(cursorPos, target);
		if (start == end)
			return;
		String updated = new StringBuilder(current).delete(start, end).toString();
		if (validator.test(updated)) {
			setText.accept(updated);
			cursorPos = selectionPos = start;
		}
	}

	public void moveByChars(int direction) {
		moveByChars(direction, false);
	}

	public void moveByChars(int direction, boolean keepSelection) {
		setCursorPos(Util.offsetByCodepoints(getText.get(), cursorPos, direction), keepSelection);
	}

	public void moveByWords(int direction) {
		moveByWords(direction, false);
	}

	public void moveByWords(int direction, boolean keepSelection) {
		setCursorPos(StringSplitter.getWordPosition(getText.get(), direction, cursorPos, true), keepSelection);
	}

	public void setCursorPos(int pos, boolean keepSelection) {
		cursorPos = Math.clamp(pos, 0, getText.get().length());
		if (!keepSelection)
			selectionPos = cursorPos;
	}

	public void setCursorToStart() {
		setCursorPos(0, false);
	}

	public void setCursorToEnd() {
		setCursorPos(getText.get().length(), false);
	}

	public void setSelectionRange(int selectionStart, int selectionEnd) {
		int length = getText.get().length();
		cursorPos = Math.clamp(selectionStart, 0, length);
		selectionPos = Math.clamp(selectionEnd, 0, length);
	}

	public int getCursorPos() {
		return cursorPos;
	}

	public int getSelectionPos() {
		return selectionPos;
	}

	public boolean isSelecting() {
		return cursorPos != selectionPos;
	}

	private String getSelected() {
		String current = getText.get();
		int start = Math.clamp(Math.min(cursorPos, selectionPos), 0, current.length());
		int end = Math.clamp(Math.max(cursorPos, selectionPos), 0, current.length());
		return current.substring(start, end);
	}

	private void deleteSelection() {
		if (!isSelecting())
			return;
		insertText("");
	}

	private void resetSelectionIfNeeded() {
		int length = getText.get().length();
		cursorPos = Math.clamp(cursorPos, 0, length);
		selectionPos = cursorPos;
	}
}
