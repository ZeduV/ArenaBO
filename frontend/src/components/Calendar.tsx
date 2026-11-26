import { useState } from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { colors, radius, spacing } from '@/theme';
import { DIAS, MESES, isoDate, parseDate, today } from '@/utils/format';

export function Calendar({ value, onChange, minDate = today() }: { value: string; onChange: (d: string) => void; minDate?: string }) {
  const base = parseDate(value);
  const [year, setYear] = useState(base.getFullYear());
  const [month, setMonth] = useState(base.getMonth());

  const first = new Date(year, month, 1);
  const offset = (first.getDay() + 6) % 7; // lunes = 0
  const days = new Date(year, month + 1, 0).getDate();
  const cells: (string | null)[] = [];
  for (let i = 0; i < offset; i++) cells.push(null);
  for (let d = 1; d <= days; d++) cells.push(isoDate(new Date(year, month, d)));
  while (cells.length % 7 !== 0) cells.push(null);

  const shift = (n: number) => {
    const d = new Date(year, month + n, 1);
    setYear(d.getFullYear());
    setMonth(d.getMonth());
  };
  const prevDisabled = isoDate(new Date(year, month, 0)) < minDate;

  return (
    <View style={s.box}>
      <View style={s.head}>
        <Pressable onPress={() => shift(-1)} disabled={prevDisabled} hitSlop={10}>
          <Text style={[s.nav, prevDisabled && { opacity: 0.3 }]}>‹</Text>
        </Pressable>
        <Text style={s.month}>
          {MESES[month]} {year}
        </Text>
        <Pressable onPress={() => shift(1)} hitSlop={10}>
          <Text style={s.nav}>›</Text>
        </Pressable>
      </View>
      <View style={s.week}>
        {DIAS.map((d) => (
          <Text key={d} style={s.dow}>
            {d}
          </Text>
        ))}
      </View>
      <View style={s.grid}>
        {cells.map((c, i) => {
          if (!c) return <View key={`e${i}`} style={s.cell} />;
          const disabled = c < minDate;
          const sel = c === value;
          return (
            <Pressable key={c} style={s.cell} disabled={disabled} onPress={() => onChange(c)}>
              <View style={[s.day, sel && { backgroundColor: colors.primary }, c === today() && !sel && { borderWidth: 1, borderColor: colors.primary }]}>
                <Text style={[s.dayText, disabled && { color: colors.border }, sel && { color: colors.onPrimary, fontWeight: '800' }]}>{Number(c.slice(8))}</Text>
              </View>
            </Pressable>
          );
        })}
      </View>
    </View>
  );
}

const s = StyleSheet.create({
  box: { backgroundColor: colors.card, borderRadius: radius.md, padding: spacing.md, borderWidth: 1, borderColor: colors.border, marginBottom: spacing.md },
  head: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: spacing.sm },
  nav: { color: colors.primary, fontSize: 28, paddingHorizontal: 12 },
  month: { color: colors.text, fontWeight: '700', fontSize: 16 },
  week: { flexDirection: 'row' },
  dow: { flex: 1, textAlign: 'center', color: colors.muted, fontSize: 12, paddingVertical: 4 },
  grid: { flexDirection: 'row', flexWrap: 'wrap' },
  cell: { width: `${100 / 7}%`, aspectRatio: 1, alignItems: 'center', justifyContent: 'center' },
  day: { width: '84%', aspectRatio: 1, borderRadius: 100, alignItems: 'center', justifyContent: 'center' },
  dayText: { color: colors.text, fontSize: 14 },
});
