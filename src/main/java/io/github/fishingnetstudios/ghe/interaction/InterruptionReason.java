package io.github.fishingnetstudios.ghe.interaction;

/**
 * Reason shared by {@link Transition#interrupt} and {@link InvocationResult.Interrupted}.
 * A parent may propagate the child's reason or choose another transition.
 * @since 0.1.0
 */
public enum InterruptionReason {
  /** The host or the {@code ghe:interrupt} action requested an interruption. */
  REQUESTED,
  /** Another invocation already owns the player's stack. */
  STACK_OCCUPIED,
  /** The host is resetting, closed or disabled. */
  SERVICE_UNAVAILABLE,
  /** The viewer is no longer online. */
  VIEWER_OFFLINE,
  /** The session reached its time limit. */
  TIMEOUT,
  /** The requested child would exceed the service's per-player session limit. */
  STACK_LIMIT_REACHED,
  /** The child flow failed to create a fresh session. */
  CHILD_CREATION_FAILED,
  /** Opening the session threw an exception. */
  OPEN_FAILED,
  /** The requested inventory view did not open. */
  OPEN_REJECTED,
  /** The prompt received more text than its configured limit. */
  INPUT_TOO_LONG,
  /** The book editor could not find a free hotbar slot. */
  NO_FREE_HOTBAR_SLOT,
  /** The player no longer held the issued book when the edit was checked. */
  BOOK_REPLACED,
  /** The responding client supplied a malformed form. */
  INVALID_DIALOG_RESPONSE
}
