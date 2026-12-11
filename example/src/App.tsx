// nitro-ui-share example: an article screen that shares its link through the system sheet.
import { useMemo, useRef, useState } from 'react'
import { AnimationCurve, TapGestureRecognizer, Text, View, type ViewRef } from 'nitro-ui-renderer'
import { Share } from 'nitro-ui-share'

const BACKGROUND = 0xffffffff
const LABEL = 0x111111ff
const SECONDARY = 0x6b7280ff
const BLUE = 0x007affff
const SURFACE = 0xf2f2f7ff

function usePress(onPress: () => void) {
  return useMemo(() => {
    const recognizer = new TapGestureRecognizer()
    recognizer.onTap = (_, view) => {
      const v = view as ViewRef
      v.setScale(0.95, 0.95, 1)
      v.animateSpring(0.4, 0.6, () => v.setScale(1, 1, 1)).startAnimation()
      onPress()
    }
    return recognizer
  }, [onPress])
}

const ARTICLE = {
  title: 'Sunrise at Morskie Oko',
  url: 'https://trailnotes.example/tatras/sunrise-at-morskie-oko',
}

export function App() {
  const toast = useRef<ViewRef>(null)
  const [message, setMessage] = useState('')

  const toastVisible = useRef(false)
  const hideTimer = useRef<ReturnType<typeof setTimeout> | undefined>(undefined)
  const show = (text: string) => {
    setMessage(text)
    const t = toast.current
    if (!t) return
    if (hideTimer.current !== undefined) clearTimeout(hideTimer.current)
    if (toastVisible.current) {
      // Already on screen: swap the text with a small pulse instead of sliding in again.
      t.setScale(1.05, 1.05, 1)
      t.animateSpring(0.3, 0.7, () => t.setScale(1, 1, 1)).startAnimation()
    } else {
      toastVisible.current = true
      t.setTranslation(0, 16, 0)
      t.animateSpring(0.4, 0.85, () => {
        t.setTranslation(0, 0, 0)
        t.opacity = 1
      }).startAnimation()
    }
    hideTimer.current = setTimeout(() => {
      toastVisible.current = false
      t.animate(0.25, AnimationCurve.EaseIn, () => {
        t.opacity = 0
        t.setTranslation(0, 8, 0)
      }).startAnimation()
    }, 1600)
  }

  const describe = (status: string, activityType?: string) => {
    if (status === 'completed') return `Shared via ${activityType?.split('.').pop() ?? 'an app'}`
    if (status === 'dismissed') return 'Share sheet closed'
    return 'Share sheet opened'
  }

  const shareArticle = usePress(() => {
    Share.share({ text: ARTICLE.title, url: ARTICLE.url, title: ARTICLE.title })
      .then(result => show(describe(result.status, result.activityType)))
      .catch(error => show(error instanceof Error ? error.message : String(error)))
  })
  const shareQuote = usePress(() => {
    Share.share({ text: '“The lake was perfectly still at 5:40.”' })
      .then(result => show(describe(result.status, result.activityType)))
      .catch(error => show(error instanceof Error ? error.message : String(error)))
  })

  return (
    <View layout={{ flex: 1, paddingTop: 64, paddingHorizontal: 20 }} style={{ background: BACKGROUND }}>
      <View layout={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
        <Text color={BLUE} fontSize={17}>‹ Journal</Text>
        <View gestureRecognizers={[shareArticle]} layout={{ paddingVertical: 6, paddingHorizontal: 12 }} style={{ background: 0x007aff1a, cornerRadius: 16 }}>
          <Text color={BLUE} fontSize={15} fontWeight="semibold">Share</Text>
        </View>
      </View>

      <View layout={{ height: 200, marginTop: 18, alignItems: 'center', justifyContent: 'center' }} style={{ background: 0xdbeafeff, cornerRadius: 18 }}>
        <Text fontSize={72}>🏔️</Text>
      </View>

      <Text color={SECONDARY} fontSize={13} fontWeight="semibold" layout={{ marginTop: 18 }}>TATRA MOUNTAINS · 4 MIN READ</Text>
      <Text color={LABEL} fontSize={28} fontWeight="bold" layout={{ marginTop: 6 }}>{ARTICLE.title}</Text>
      <Text color={0x374151ff} fontSize={17} lineHeight={25} layout={{ marginTop: 10 }}>
        We left the car park at 3:30 and walked the last kilometre by headlamp. The lake was perfectly still when the first light hit the peaks.
      </Text>

      <View gestureRecognizers={[shareQuote]} layout={{ marginTop: 18, padding: 14 }} style={{ background: SURFACE, cornerRadius: 12 }}>
        <Text color={LABEL} fontSize={16} fontWeight="medium">“The lake was perfectly still at 5:40.”</Text>
        <Text color={BLUE} fontSize={14} layout={{ marginTop: 6 }}>Share quote</Text>
      </View>

      <View gestureRecognizers={[shareArticle]} layout={{ height: 52, marginTop: 22, alignItems: 'center', justifyContent: 'center' }} style={{ background: BLUE, cornerRadius: 14 }}>
        <Text color={BACKGROUND} fontSize={17} fontWeight="semibold">Share article</Text>
      </View>

      <View ref={toast} layout={{ position: 'absolute', bottom: 44, left: 20, right: 20, alignItems: 'center' }} style={{ opacity: 0 }}>
        <View layout={{ paddingVertical: 10, paddingHorizontal: 16 }} style={{ background: 0x1c1c1eff, cornerRadius: 20 }}>
          <Text layout={{ paddingRight: 1 }} color={BACKGROUND} fontSize={15} fontWeight="medium" numberOfLines={1} iosRenderer="core-text">{message}</Text>
        </View>
      </View>
    </View>
  )
}
