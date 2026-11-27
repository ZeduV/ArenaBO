import { Pressable, StyleSheet, Text, View } from 'react-native';
import { colors, radius, spacing } from '@/theme';
import type { Franja } from '@/types';
import { hhmm } from '@/utils/format';

export function SlotPicker({ franjas, selected, onSelect, horas = 1 }: { franjas: Franja[]; selected: string | null; onSelect: (horaInicio: string) => void; horas?: number }) {
  const selIdx = selected ? franjas.findIndex((f) => hhmm(f.horaInicio) === selected) : -1;
  return (
    <View>
      <View style={s.legend}>
        <Text style={[s.dot, { color: colors.primary }]}>● Disponible</Text>
        <Text style={[s.dot, { color: colors.danger }]}>● Ocupado</Text>
      </View>
      <View style={s.grid}>
        {franjas.map((f, i) => {
          const inRange = selIdx >= 0 && i >= selIdx && i < selIdx + horas;
          const color = f.disponible ? colors.primary : colors.danger;
          return (
            <Pressable
              key={f.horaInicio}
              disabled={!f.disponible}
              onPress={() => onSelect(hhmm(f.horaInicio))}
              style={[s.slot, { borderColor: color }, inRange && { backgroundColor: colors.primary, borderColor: colors.primary }, !f.disponible && { opacity: 0.45 }]}
            >
              <Text style={[s.time, inRange && { color: colors.onPrimary }]}>
                {hhmm(f.horaInicio)} - {hhmm(f.horaFin)}
              </Text>
              <Text style={[s.state, { color: inRange ? colors.onPrimary : color }]}>{f.disponible ? 'Libre' : (f.motivo ?? 'Ocupado')}</Text>
            </Pressable>
          );
        })}
      </View>
    </View>
  );
}

const s = StyleSheet.create({
  legend: { flexDirection: 'row', gap: spacing.lg, marginBottom: spacing.sm },
  dot: { fontSize: 12 },
  grid: { flexDirection: 'row', flexWrap: 'wrap', gap: spacing.sm },
  slot: { width: '48%', borderWidth: 1.5, borderRadius: radius.md, padding: spacing.md, backgroundColor: colors.card },
  time: { color: colors.text, fontWeight: '700', fontSize: 14 },
  state: { fontSize: 11, marginTop: 2 },
});

