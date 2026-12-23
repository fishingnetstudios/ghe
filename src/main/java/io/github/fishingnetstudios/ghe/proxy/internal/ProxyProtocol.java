package io.github.fishingnetstudios.ghe.proxy.internal;

import io.github.fishingnetstudios.ghe.proxy.HostAndPort;
import org.bukkit.plugin.messaging.Messenger;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/** Framing for the built-in BungeeCord protocol. */
public final class ProxyProtocol {
    public static final Reply<Integer> PLAYER_COUNT = new Reply<>("PlayerCount", true, DataInputStream::readInt);
    public static final Reply<List<String>> PLAYER_LIST = new Reply<>("PlayerList", true, ProxyProtocol::readList);
    public static final Reply<List<String>> GET_SERVERS = new Reply<>("GetServers", false, ProxyProtocol::readList);
    public static final Reply<String> GET_SERVER = new Reply<>("GetServer", false, input -> input.readUTF());
    public static final Reply<String> GET_PLAYER_SERVER = new Reply<>("GetPlayerServer", true, input -> input.readUTF());
    public static final Reply<UUID> UUID_SELF = new Reply<>("UUID", false, ProxyProtocol::readUuid);
    public static final Reply<UUID> UUID_OTHER = new Reply<>("UUIDOther", true, ProxyProtocol::readUuid);
    public static final Reply<HostAndPort> IP = new Reply<>("IP", false, ProxyProtocol::readPlayerAddress);
    public static final Reply<HostAndPort> IP_OTHER = new Reply<>("IPOther", true, ProxyProtocol::readPlayerAddress);
    public static final Reply<HostAndPort> SERVER_IP = new Reply<>("ServerIP", true,
            input -> new HostAndPort(input.readUTF(), input.readUnsignedShort()));

    private static final Map<String, Reply<?>> REPLIES = Stream.of(PLAYER_COUNT, PLAYER_LIST, GET_SERVERS, GET_SERVER,
            GET_PLAYER_SERVER, UUID_SELF, UUID_OTHER, IP, IP_OTHER, SERVER_IP)
            .collect(Collectors.toUnmodifiableMap(Reply::command, Function.identity()));

    private ProxyProtocol() {
    }

    public static byte[] message(String... fields) {
        return encode(null, fields);
    }

    public static byte[] forward(String command, String target, String label, byte[] payload) {
        checkNotNull(payload, "payload");
        checkArgument(payload.length <= Short.MAX_VALUE, "Forwarded payload exceeds %s bytes", Short.MAX_VALUE);
        return encode(payload, command, name(target, "target"), label(label));
    }

    public static String name(String value, String field) {
        checkArgument(!checkNotNull(value, field).isBlank(), "%s must not be blank", field);
        return value;
    }

    public static String label(String label) {
        name(label, "subchannel");
        checkArgument(!REPLIES.containsKey(label), "Forwarding label is reserved for proxy replies: %s", label);
        return label;
    }

    private static byte[] encode(byte[] payload, String... fields) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            for (String field : fields) {
                output.writeUTF(checkNotNull(field, "plugin message field"));
            }
            if (payload != null) {
                output.writeShort(payload.length);
                output.write(payload);
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException("Could not encode " + fields[0] + " plugin message", exception);
        }
        checkArgument(bytes.size() <= Messenger.MAX_MESSAGE_SIZE, "Plugin message exceeds Paper's payload limit");
        return bytes.toByteArray();
    }

    public static DataInputStream input(byte[] bytes) {
        return new DataInputStream(new ByteArrayInputStream(bytes));
    }

    public static Reply<?> reply(String command) {
        return REPLIES.get(command);
    }

    public static byte[] readForward(DataInputStream input) throws IOException {
        int length = input.readShort();
        if (length < 0 || length != input.available()) {
            throw new IOException("Invalid forwarded payload length: " + length);
        }
        return input.readNBytes(length);
    }

    private static List<String> readList(DataInputStream input) throws IOException {
        String list = input.readUTF();
        return list.isEmpty() ? List.of() : List.copyOf(Arrays.asList(list.split(", ", -1)));
    }

    private static UUID readUuid(DataInputStream input) throws IOException {
        String uuid = input.readUTF();
        if (uuid.length() == 32) {
            uuid = uuid.substring(0, 8) + "-" + uuid.substring(8, 12) + "-" + uuid.substring(12, 16)
                    + "-" + uuid.substring(16, 20) + "-" + uuid.substring(20);
        }
        UUID result = UUID.fromString(uuid);
        if (!result.toString().equalsIgnoreCase(uuid)) {
            throw new IOException("Invalid proxy UUID");
        }
        return result;
    }

    private static HostAndPort readPlayerAddress(DataInputStream input) throws IOException {
        return new HostAndPort(input.readUTF(), input.readInt());
    }

    public record ReplyKey(String command, String target) {
    }

    public record Reply<T>(String command, boolean echoesTarget, Decoder<T> decoder) {
        public ReplyKey key(String target) {
            return new ReplyKey(command, echoesTarget ? target.toLowerCase(Locale.ROOT) : "");
        }

        public ReplyKey readKey(DataInputStream input) throws IOException {
            return key(echoesTarget ? input.readUTF() : "");
        }

        public T read(DataInputStream input) throws IOException {
            T value = decoder.read(input);
            if (input.available() != 0) {
                throw new IOException("Unexpected trailing data in " + command + " response");
            }
            return value;
        }
    }

    @FunctionalInterface
    public interface Decoder<T> {
        T read(DataInputStream input) throws IOException;
    }
}
