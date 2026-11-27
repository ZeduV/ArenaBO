import { useRouter } from 'expo-router';
import type { ReactNode } from 'react';
import {
  ActivityIndicator,
  Image,
  Pressable,
  RefreshControl,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
  type StyleProp,
  type TextInputProps,
  type TextStyle,
  type ViewStyle,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { colors, radius, spacing } from '@/theme';

export function Screen({
  title,
  subtitle,
  back,
  children,
  scroll = true,
  onRefresh,
  refreshing = false,
  right,
}: {
  title?: string;
  subtitle?: string;
  back?: boolean;
  children: ReactNode;
  scroll?: boolean;
  onRefresh?: () => void;
  refreshing?: boolean;
  right?: ReactNode;
}) {
  const router = useRouter();
  const header = title ? (
    <View style={s.header}>
      {back ? (
        <Pressable onPress={() => router.back()} style={s.back} hitSlop={10}>
          <Text style={s.backText}>‹</Text>
        </Pressable>
      ) : null}
      <View style={{ flex: 1 }}>
        <Text style={s.title}>{title}</Text>
        {subtitle ? <Text style={s.subtitle}>{subtitle}</Text> : null}
      </View>
      {right}
    </View>
  ) : null;
  return (
    <SafeAreaView style={s.screen} edges={['top', 'left', 'right']}>
      {header}
      {scroll ? (
        <ScrollView
          contentContainerStyle={s.content}
          keyboardShouldPersistTaps="handled"
          refreshControl={onRefresh ? <RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor={colors.primary} /> : undefined}
        >
          {children}
        </ScrollView>
      ) : (
        <View style={s.content}>{children}</View>
      )}
    </SafeAreaView>
  );
}

export function Card({ children, style, onPress }: { children: ReactNode; style?: StyleProp<ViewStyle>; onPress?: () => void }) {
  if (onPress) {
    return (
      <Pressable onPress={onPress} style={({ pressed }) => [s.card, style, pressed && { opacity: 0.85 }]}>
        {children}
      </Pressable>
    );
  }
  return <View style={[s.card, style]}>{children}</View>;
}

export function H2({ children }: { children: ReactNode }) {
  return <Text style={s.h2}>{children}</Text>;
}
export function Body({ children, muted, style }: { children: ReactNode; muted?: boolean; style?: StyleProp<TextStyle> }) {
  return <Text style={[s.body, muted && { color: colors.muted }, style]}>{children}</Text>;
}
export function Row({ children, style }: { children: ReactNode; style?: StyleProp<ViewStyle> }) {
  return <View style={[s.row, style]}>{children}</View>;
}

export function Button({
  title,
  onPress,
  variant = 'primary',
  loading,
  disabled,
  small,
}: {
  title: string;
  onPress: () => void;
  variant?: 'primary' | 'secondary' | 'danger' | 'ghost';
  loading?: boolean;
  disabled?: boolean;
  small?: boolean;
}) {
  const bg = { primary: colors.primary, secondary: colors.cardAlt, danger: colors.danger, ghost: 'transparent' }[variant];
  const fg = variant === 'primary' ? colors.onPrimary : colors.text;
  const off = disabled || loading;
  return (
    <Pressable
      onPress={onPress}
      disabled={off}
      style={({ pressed }) => [
        s.btn,
        small && { paddingVertical: 8, paddingHorizontal: 12 },
        { backgroundColor: bg, opacity: off ? 0.5 : pressed ? 0.85 : 1 },
        variant === 'ghost' && { borderWidth: 1, borderColor: colors.border },
      ]}
    >
      {loading ? <ActivityIndicator color={fg} /> : <Text style={[s.btnText, { color: fg }, small && { fontSize: 13 }]}>{title}</Text>}
    </Pressable>
  );
}

export function Input({ label, error, ...props }: TextInputProps & { label?: string; error?: string }) {
  return (
    <View style={{ marginBottom: spacing.md }}>
      {label ? <Text style={s.label}>{label}</Text> : null}
      <TextInput
        placeholderTextColor={colors.muted}
        autoCapitalize="none"
        {...props}
        style={[s.input, props.multiline && { minHeight: 80, textAlignVertical: 'top' }, error ? { borderColor: colors.danger } : null]}
      />
      {error ? <Text style={s.error}>{error}</Text> : null}
    </View>
  );
}

export function Chip({ label, selected, onPress }: { label: string; selected?: boolean; onPress?: () => void }) {
  return (
    <Pressable onPress={onPress} style={[s.chip, selected && { backgroundColor: colors.primary, borderColor: colors.primary }]}>
      <Text style={[s.chipText, selected && { color: colors.onPrimary, fontWeight: '700' }]}>{label}</Text>
    </Pressable>
  );
}
export function ChipRow({ children }: { children: ReactNode }) {
  return <View style={s.chipRow}>{children}</View>;
}

const toneColor = { ok: colors.primary, warn: colors.warning, bad: colors.danger, info: colors.info, neutral: colors.muted };
export function Badge({ label, tone = 'neutral' }: { label: string; tone?: keyof typeof toneColor }) {
  const c = toneColor[tone];
  return (
    <View style={[s.badge, { borderColor: c }]}>
      <Text style={[s.badgeText, { color: c }]}>{label}</Text>
    </View>
  );
}
export function estadoTone(e: string | null | undefined): keyof typeof toneColor {
  switch (e) {
    case 'CONFIRMADA':
    case 'PAGADO':
    case 'APROBADO':
      return 'ok';
    case 'PENDIENTE':
      return 'warn';
    case 'CANCELADA':
    case 'RECHAZADO':
    case 'SUSPENDIDO':
      return 'bad';
    case 'FINALIZADA':
    case 'REEMBOLSADO':
      return 'info';
    default:
      return 'neutral';
  }
}

export function Loading({ text = 'Cargando…' }: { text?: string }) {
  return (
    <View style={s.center}>
      <ActivityIndicator size="large" color={colors.primary} />
      <Text style={[s.body, { color: colors.muted, marginTop: spacing.md }]}>{text}</Text>
    </View>
  );
}
export function ErrorView({ message, onRetry }: { message: string; onRetry?: () => void }) {
  return (
    <View style={s.center}>
      <Text style={{ fontSize: 36 }}>⚠️</Text>
      <Text style={[s.body, { textAlign: 'center', marginVertical: spacing.md }]}>{message}</Text>
      {onRetry ? <Button title="Reintentar" onPress={onRetry} variant="secondary" /> : null}
    </View>
  );
}
export function Empty({ title, hint }: { title: string; hint?: string }) {
  return (
    <View style={s.center}>
      <Text style={{ fontSize: 36 }}>🏟️</Text>
      <Text style={[s.h2, { marginTop: spacing.sm }]}>{title}</Text>
      {hint ? <Text style={[s.body, { color: colors.muted, textAlign: 'center' }]}>{hint}</Text> : null}
    </View>
  );
}

export function Photo({ uri, height = 160 }: { uri?: string; height?: number }) {
  if (!uri) {
    return (
      <View style={[s.photoPh, { height }]}>
        <Text style={{ fontSize: 40 }}>⚽</Text>
      </View>
    );
  }
  return <Image source={{ uri }} style={{ height, width: '100%', borderRadius: radius.md, backgroundColor: colors.cardAlt }} resizeMode="cover" />;
}

export function Stat({ label, value }: { label: string; value: string | number }) {
  return (
    <View style={s.stat}>
      <Text style={s.statValue}>{value}</Text>
      <Text style={s.statLabel}>{label}</Text>
    </View>
  );
}

export function Gap({ h = spacing.md }: { h?: number }) {
  return <View style={{ height: h }} />;
}

const s = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  content: { padding: spacing.lg, paddingBottom: 40, flexGrow: 1 },
  header: { flexDirection: 'row', alignItems: 'center', paddingHorizontal: spacing.lg, paddingVertical: spacing.md, gap: spacing.md },
  back: { width: 36, height: 36, borderRadius: 18, backgroundColor: colors.card, alignItems: 'center', justifyContent: 'center' },
  backText: { color: colors.text, fontSize: 26, marginTop: -3 },
  title: { color: colors.text, fontSize: 24, fontWeight: '800' },
  subtitle: { color: colors.muted, fontSize: 13, marginTop: 2 },
  card: { backgroundColor: colors.card, borderRadius: radius.md, padding: spacing.lg, marginBottom: spacing.md, borderWidth: 1, borderColor: colors.border },
  h2: { color: colors.text, fontSize: 17, fontWeight: '700', marginBottom: spacing.xs },
  body: { color: colors.text, fontSize: 14 },
  row: { flexDirection: 'row', alignItems: 'center', gap: spacing.sm, flexWrap: 'wrap' },
  btn: { paddingVertical: 14, paddingHorizontal: 18, borderRadius: radius.md, alignItems: 'center', justifyContent: 'center', marginBottom: spacing.sm },
  btnText: { fontSize: 15, fontWeight: '700' },
  label: { color: colors.muted, fontSize: 12, marginBottom: 6, fontWeight: '600' },
  input: { backgroundColor: colors.cardAlt, color: colors.text, borderRadius: radius.md, paddingHorizontal: 14, paddingVertical: 12, fontSize: 15, borderWidth: 1, borderColor: colors.border },
  error: { color: colors.danger, fontSize: 12, marginTop: 4 },
  chip: { paddingVertical: 7, paddingHorizontal: 14, borderRadius: radius.pill, borderWidth: 1, borderColor: colors.border, backgroundColor: colors.card },
  chipText: { color: colors.text, fontSize: 13 },
  chipRow: { flexDirection: 'row', flexWrap: 'wrap', gap: spacing.sm, marginBottom: spacing.md },
  badge: { borderWidth: 1, borderRadius: radius.pill, paddingVertical: 2, paddingHorizontal: 9 },
  badgeText: { fontSize: 11, fontWeight: '700' },
  center: { alignItems: 'center', justifyContent: 'center', padding: spacing.xl },
  photoPh: { width: '100%', backgroundColor: colors.cardAlt, borderRadius: radius.md, alignItems: 'center', justifyContent: 'center' },
  stat: { flexBasis: '47%', flexGrow: 1, backgroundColor: colors.card, borderRadius: radius.md, padding: spacing.lg, borderWidth: 1, borderColor: colors.border },
  statValue: { color: colors.primary, fontSize: 26, fontWeight: '800' },
  statLabel: { color: colors.muted, fontSize: 12, marginTop: 2 },
});

